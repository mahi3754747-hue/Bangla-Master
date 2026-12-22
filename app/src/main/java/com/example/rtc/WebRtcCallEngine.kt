package com.example.rtc

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.projection.MediaProjection
import android.util.Log
import com.example.data.SocialRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.webrtc.AudioSource
import org.webrtc.AudioTrack
import org.webrtc.Camera2Enumerator
import org.webrtc.CameraVideoCapturer
import org.webrtc.DataChannel
import org.webrtc.DefaultVideoDecoderFactory
import org.webrtc.DefaultVideoEncoderFactory
import org.webrtc.EglBase
import org.webrtc.IceCandidate
import org.webrtc.MediaConstraints
import org.webrtc.MediaStream
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.RtpReceiver
import org.webrtc.ScreenCapturerAndroid
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import org.webrtc.SurfaceTextureHelper
import org.webrtc.VideoCapturer
import org.webrtc.VideoSource
import org.webrtc.VideoTrack

/**
 * Built-in WebRTC engine using io.getstream:stream-webrtc-android and Firebase Firestore signaling.
 * Uses free public STUN (stun:stun.l.google.com:19302) so zero extra API key is required.
 */
class WebRtcCallEngine(
    private val context: Context,
    private val socialRepo: SocialRepository,
    private val callId: String,
    private val myUid: String,
    private val isVideoCall: Boolean
) {
    private val tag = "WebRtcCallEngine"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val eglBase: EglBase = EglBase.create()
    private val audioManager = context.getSystemService(AudioManager::class.java)

    private var factory: PeerConnectionFactory? = null
    private var localAudioSource: AudioSource? = null
    private var localAudioTrack: AudioTrack? = null
    private var localVideoSource: VideoSource? = null
    private var localVideoCapturer: VideoCapturer? = null
    private var screenCapturer: ScreenCapturerAndroid? = null
    private var surfaceTextureHelper: SurfaceTextureHelper? = null

    private val _localVideoTrack = MutableStateFlow<VideoTrack?>(null)
    val localVideoTrack: StateFlow<VideoTrack?> = _localVideoTrack.asStateFlow()

    private val _remoteVideoTracks = MutableStateFlow<Map<String, VideoTrack>>(emptyMap())
    val remoteVideoTracks: StateFlow<Map<String, VideoTrack>> = _remoteVideoTracks.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _isCameraOn = MutableStateFlow(isVideoCall)
    val isCameraOn: StateFlow<Boolean> = _isCameraOn.asStateFlow()

    private val _isSpeakerOn = MutableStateFlow(isVideoCall)
    val isSpeakerOn: StateFlow<Boolean> = _isSpeakerOn.asStateFlow()

    private val _isScreenSharing = MutableStateFlow(false)
    val isScreenSharing: StateFlow<Boolean> = _isScreenSharing.asStateFlow()

    private val _connectionLabel = MutableStateFlow("সংযুক্ত হচ্ছে...")
    val connectionLabel: StateFlow<String> = _connectionLabel.asStateFlow()

    private val peerConnections = mutableMapOf<String, PeerConnection>()
    private val seenOffers = mutableSetOf<String>()
    private val seenAnswers = mutableSetOf<String>()
    private val seenIceIds = mutableSetOf<String>()
    private var signalingJobs = mutableListOf<Job>()

    private val iceServers = listOf(
        PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer(),
        PeerConnection.IceServer.builder("stun:stun1.l.google.com:19302").createIceServer()
    )

    fun start(initialPeers: List<String>) {
        configureAudio(speaker = isVideoCall)
        initFactoryAndLocalTracks()
        listenToSignaling()
        connectToPeers(initialPeers)
    }

    fun connectToPeers(peerUids: List<String>) {
        peerUids
            .filter { it.isNotBlank() && it != myUid }
            .distinct()
            .forEach { peerUid ->
                if (peerUid !in peerConnections) {
                    val pc = getOrCreatePeer(peerUid)
                    // Deterministic offerer avoids SDP glare in mesh calls
                    if (myUid < peerUid) {
                        createAndSendOffer(peerUid, pc)
                    }
                }
            }
    }

    private fun initFactoryAndLocalTracks() {
        PeerConnectionFactory.initialize(
            PeerConnectionFactory.InitializationOptions.builder(context.applicationContext)
                .setEnableInternalTracer(false)
                .createInitializationOptions()
        )
        val encoderFactory = DefaultVideoEncoderFactory(eglBase.eglBaseContext, true, true)
        val decoderFactory = DefaultVideoDecoderFactory(eglBase.eglBaseContext)
        factory = PeerConnectionFactory.builder()
            .setVideoEncoderFactory(encoderFactory)
            .setVideoDecoderFactory(decoderFactory)
            .createPeerConnectionFactory()

        val f = factory ?: return
        val audioConstraints = MediaConstraints()
        localAudioSource = f.createAudioSource(audioConstraints)
        localAudioTrack = f.createAudioTrack("bm_audio_$myUid", localAudioSource)?.apply {
            setEnabled(true)
        }

        if (isVideoCall) {
            startCameraTrack()
        }
    }

    private fun startCameraTrack() {
        val f = factory ?: return
        runCatching {
            val enumerator = Camera2Enumerator(context)
            val deviceName = enumerator.deviceNames.firstOrNull { enumerator.isFrontFacing(it) }
                ?: enumerator.deviceNames.firstOrNull()
                ?: return
            val capturer = enumerator.createCapturer(deviceName, null) ?: return
            stopActiveCapturers()
            val helper = SurfaceTextureHelper.create("bm_cam_thread", eglBase.eglBaseContext)
            val vSource = localVideoSource ?: f.createVideoSource(false).also { localVideoSource = it }
            capturer.initialize(helper, context.applicationContext, vSource.capturerObserver)
            capturer.startCapture(640, 480, 24)
            localVideoCapturer = capturer
            surfaceTextureHelper = helper
            val track = _localVideoTrack.value ?: f.createVideoTrack("bm_video_$myUid", vSource).also {
                _localVideoTrack.value = it
                peerConnections.values.forEach { pc -> pc.addTrack(it, listOf("bm_stream_$myUid")) }
            }
            track.setEnabled(true)
            _isCameraOn.value = true
            _isScreenSharing.value = false
        }.onFailure { Log.w(tag, "Camera start failed", it) }
    }

    fun startScreenShare(resultCode: Int, data: Intent) {
        val f = factory ?: return
        runCatching {
            val capturer = ScreenCapturerAndroid(data, object : MediaProjection.Callback() {
                override fun onStop() {
                    scope.launch { stopScreenShare() }
                }
            })
            stopActiveCapturers()
            val helper = SurfaceTextureHelper.create("bm_screen_thread", eglBase.eglBaseContext)
            val vSource = localVideoSource ?: f.createVideoSource(true).also { localVideoSource = it }
            capturer.initialize(helper, context.applicationContext, vSource.capturerObserver)
            capturer.startCapture(720, 1280, 15)
            screenCapturer = capturer
            surfaceTextureHelper = helper
            val track = _localVideoTrack.value ?: f.createVideoTrack("bm_video_$myUid", vSource).also {
                _localVideoTrack.value = it
                peerConnections.values.forEach { pc -> pc.addTrack(it, listOf("bm_stream_$myUid")) }
            }
            track.setEnabled(true)
            _isScreenSharing.value = true
            _isCameraOn.value = true
            scope.launch { socialRepo.setScreenSharingUid(callId, myUid) }
            CallForegroundService.start(context, "Screen Sharing", isVideo = true, isScreenShare = true)
        }.onFailure {
            Log.w(tag, "Screen share failed", it)
        }
    }

    fun stopScreenShare() {
        if (!_isScreenSharing.value) return
        _isScreenSharing.value = false
        scope.launch { socialRepo.setScreenSharingUid(callId, "") }
        if (isVideoCall) {
            startCameraTrack()
            CallForegroundService.start(context, "Video Call", isVideo = true, isScreenShare = false)
        } else {
            stopActiveCapturers()
            _localVideoTrack.value?.setEnabled(false)
            _isCameraOn.value = false
            CallForegroundService.start(context, "Audio Call", isVideo = false, isScreenShare = false)
        }
    }

    fun toggleMute() {
        val next = !_isMuted.value
        _isMuted.value = next
        localAudioTrack?.setEnabled(!next)
    }

    fun toggleSpeaker() {
        val next = !_isSpeakerOn.value
        _isSpeakerOn.value = next
        configureAudio(next)
    }

    fun toggleCamera() {
        val next = !_isCameraOn.value
        _isCameraOn.value = next
        if (next && localVideoCapturer == null && screenCapturer == null) {
            startCameraTrack()
        } else {
            _localVideoTrack.value?.setEnabled(next)
        }
    }

    fun flipCamera() {
        (localVideoCapturer as? CameraVideoCapturer)?.switchCamera(null)
    }

    private fun configureAudio(speaker: Boolean) {
        runCatching {
            audioManager?.mode = AudioManager.MODE_IN_COMMUNICATION
            @Suppress("DEPRECATION")
            audioManager?.isSpeakerphoneOn = speaker
        }
    }

    private fun getOrCreatePeer(peerUid: String): PeerConnection {
        peerConnections[peerUid]?.let { return it }
        val rtcConfig = PeerConnection.RTCConfiguration(iceServers).apply {
            sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
        }
        val pc = factory!!.createPeerConnection(rtcConfig, object : PeerConnection.Observer {
            override fun onIceCandidate(candidate: IceCandidate) {
                scope.launch {
                    socialRepo.addIceCandidate(
                        callId = callId,
                        fromUid = myUid,
                        toUid = peerUid,
                        sdpMid = candidate.sdpMid ?: "",
                        sdpMLineIndex = candidate.sdpMLineIndex,
                        candidate = candidate.sdp
                    )
                }
            }

            override fun onIceConnectionChange(state: PeerConnection.IceConnectionState) {
                scope.launch {
                    when (state) {
                        PeerConnection.IceConnectionState.CONNECTED,
                        PeerConnection.IceConnectionState.COMPLETED -> _connectionLabel.value = "সংযুক্ত ✓"
                        PeerConnection.IceConnectionState.DISCONNECTED -> _connectionLabel.value = "পুনঃসংযোগ হচ্ছে..."
                        PeerConnection.IceConnectionState.FAILED -> _connectionLabel.value = "নেটওয়ার্ক সমস্যা (STUN)"
                        else -> Unit
                    }
                }
            }

            override fun onTrack(transceiver: org.webrtc.RtpTransceiver?) {
                val track = transceiver?.receiver?.track()
                if (track is VideoTrack) {
                    scope.launch {
                        _remoteVideoTracks.value = _remoteVideoTracks.value + (peerUid to track)
                    }
                }
            }

            override fun onAddTrack(receiver: RtpReceiver?, streams: Array<out MediaStream>?) {
                val track = receiver?.track()
                if (track is VideoTrack) {
                    scope.launch {
                        _remoteVideoTracks.value = _remoteVideoTracks.value + (peerUid to track)
                    }
                }
            }

            override fun onSignalingChange(s: PeerConnection.SignalingState?) = Unit
            override fun onIceConnectionReceivingChange(b: Boolean) = Unit
            override fun onIceGatheringChange(s: PeerConnection.IceGatheringState?) = Unit
            override fun onIceCandidatesRemoved(c: Array<out IceCandidate>?) = Unit
            override fun onAddStream(stream: MediaStream?) = Unit
            override fun onRemoveStream(stream: MediaStream?) = Unit
            override fun onDataChannel(dc: DataChannel?) = Unit
            override fun onRenegotiationNeeded() = Unit
        })!!

        localAudioTrack?.let { pc.addTrack(it, listOf("bm_stream_$myUid")) }
        _localVideoTrack.value?.let { pc.addTrack(it, listOf("bm_stream_$myUid")) }
        peerConnections[peerUid] = pc
        return pc
    }

    private fun createAndSendOffer(peerUid: String, pc: PeerConnection) {
        val constraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", "true"))
        }
        pc.createOffer(object : SimpleSdpObserver() {
            override fun onCreateSuccess(desc: SessionDescription) {
                pc.setLocalDescription(SimpleSdpObserver(), desc)
                scope.launch { socialRepo.writeOffer(callId, myUid, peerUid, desc.description) }
            }
        }, constraints)
    }

    private fun listenToSignaling() {
        signalingJobs += scope.launch {
            socialRepo.observeOffersFor(callId, myUid).collect { offers ->
                offers.forEach { (id, fromUid, sdp) ->
                    if (seenOffers.add("$id:${sdp.hashCode()}")) {
                        val pc = getOrCreatePeer(fromUid)
                        pc.setRemoteDescription(object : SimpleSdpObserver() {
                            override fun onSetSuccess() {
                                val constraints = MediaConstraints()
                                pc.createAnswer(object : SimpleSdpObserver() {
                                    override fun onCreateSuccess(answer: SessionDescription) {
                                        pc.setLocalDescription(SimpleSdpObserver(), answer)
                                        scope.launch { socialRepo.writeAnswer(callId, myUid, fromUid, answer.description) }
                                    }
                                }, constraints)
                            }
                        }, SessionDescription(SessionDescription.Type.OFFER, sdp))
                    }
                }
            }
        }

        signalingJobs += scope.launch {
            socialRepo.observeAnswersFor(callId, myUid).collect { answers ->
                answers.forEach { (id, fromUid, sdp) ->
                    if (seenAnswers.add("$id:${sdp.hashCode()}")) {
                        val pc = peerConnections[fromUid] ?: return@forEach
                        pc.setRemoteDescription(SimpleSdpObserver(), SessionDescription(SessionDescription.Type.ANSWER, sdp))
                    }
                }
            }
        }

        signalingJobs += scope.launch {
            socialRepo.observeIceCandidatesFor(callId, myUid).collect { candidates ->
                candidates.forEach { ice ->
                    if (ice.id.isNotBlank() && seenIceIds.add(ice.id)) {
                        val pc = getOrCreatePeer(ice.fromUid)
                        pc.addIceCandidate(IceCandidate(ice.sdpMid, ice.sdpMLineIndex, ice.candidate))
                    }
                }
            }
        }
    }

    private fun stopActiveCapturers() {
        runCatching { localVideoCapturer?.stopCapture() }
        runCatching { localVideoCapturer?.dispose() }
        localVideoCapturer = null
        runCatching { screenCapturer?.stopCapture() }
        runCatching { screenCapturer?.dispose() }
        screenCapturer = null
        runCatching { surfaceTextureHelper?.dispose() }
        surfaceTextureHelper = null
    }

    fun release() {
        signalingJobs.forEach { it.cancel() }
        signalingJobs.clear()
        stopActiveCapturers()
        peerConnections.values.forEach { runCatching { it.close(); it.dispose() } }
        peerConnections.clear()
        runCatching { _localVideoTrack.value?.dispose() }
        _localVideoTrack.value = null
        _remoteVideoTracks.value = emptyMap()
        runCatching { localVideoSource?.dispose() }
        localVideoSource = null
        runCatching { localAudioTrack?.dispose() }
        localAudioTrack = null
        runCatching { localAudioSource?.dispose() }
        localAudioSource = null
        runCatching { factory?.dispose() }
        factory = null
        runCatching { eglBase.release() }
        runCatching { audioManager?.mode = AudioManager.MODE_NORMAL }
        scope.cancel()
    }

    private open class SimpleSdpObserver : SdpObserver {
        override fun onCreateSuccess(desc: SessionDescription) = Unit
        override fun onSetSuccess() = Unit
        override fun onCreateFailure(error: String?) = Unit
        override fun onSetFailure(error: String?) = Unit
    }
}
