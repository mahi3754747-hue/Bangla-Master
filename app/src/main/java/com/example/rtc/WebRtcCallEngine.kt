package com.example.rtc

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.projection.MediaProjection
import android.os.Build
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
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
import org.webrtc.RtpSender
import org.webrtc.RtpTransceiver
import org.webrtc.ScreenCapturerAndroid
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import org.webrtc.SurfaceTextureHelper
import org.webrtc.VideoCapturer
import org.webrtc.VideoSource
import org.webrtc.VideoTrack
import org.webrtc.audio.JavaAudioDeviceModule

/**
 * Hardened WebRTC engine (io.getstream:stream-webrtc-android + Firestore signaling):
 * - Proper JavaAudioDeviceModule with hardware AEC/NS
 * - AudioFocusRequest + Android 12+ setCommunicationDevice routing
 * - ICE candidate buffering until remoteDescription is set
 * - Explicit remote AudioTrack enabling & volume boost
 * - Separate camera vs screencast VideoSource with RtpSender track swap + SDP renegotiation
 * - Android 14+ MediaProjection foreground service ready barrier before capture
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
    private var audioFocusRequest: AudioFocusRequest? = null

    private var factory: PeerConnectionFactory? = null
    private var audioDeviceModule: JavaAudioDeviceModule? = null
    private var localAudioSource: AudioSource? = null
    private var localAudioTrack: AudioTrack? = null
    private var cameraVideoSource: VideoSource? = null
    private var screenVideoSource: VideoSource? = null
    private var localCameraTrack: VideoTrack? = null
    private var localScreenTrack: VideoTrack? = null
    private var localVideoCapturer: VideoCapturer? = null
    private var screenCapturer: ScreenCapturerAndroid? = null
    private var surfaceTextureHelper: SurfaceTextureHelper? = null

    private val _localVideoTrack = MutableStateFlow<VideoTrack?>(null)
    val localVideoTrack: StateFlow<VideoTrack?> = _localVideoTrack.asStateFlow()

    private val _remoteVideoTracks = MutableStateFlow<Map<String, VideoTrack>>(emptyMap())
    val remoteVideoTracks: StateFlow<Map<String, VideoTrack>> = _remoteVideoTracks.asStateFlow()

    private val remoteAudioTracks = mutableMapOf<String, AudioTrack>()
    private val videoSenders = mutableMapOf<String, RtpSender>()
    private val pendingRemoteIce = mutableMapOf<String, MutableList<IceCandidate>>()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _isCameraOn = MutableStateFlow(isVideoCall)
    val isCameraOn: StateFlow<Boolean> = _isCameraOn.asStateFlow()

    private val _isFrontCamera = MutableStateFlow(true)
    val isFrontCamera: StateFlow<Boolean> = _isFrontCamera.asStateFlow()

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
    private val signalingJobs = mutableListOf<Job>()

    private val iceServers = listOf(
        PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer(),
        PeerConnection.IceServer.builder("stun:stun1.l.google.com:19302").createIceServer(),
        PeerConnection.IceServer.builder("stun:stun2.l.google.com:19302").createIceServer(),
        PeerConnection.IceServer.builder("stun:stun3.l.google.com:19302").createIceServer()
    )

    fun start(initialPeers: List<String>) {
        requestAudioFocus()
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
        val adm = JavaAudioDeviceModule.builder(context.applicationContext)
            // Software AEC/NS avoids silent-PCM mic bugs present in several budget Android OEM firmwares.
            .setUseHardwareAcousticEchoCanceler(false)
            .setUseHardwareNoiseSuppressor(false)
            .setAudioRecordErrorCallback(object : JavaAudioDeviceModule.AudioRecordErrorCallback {
                override fun onWebRtcAudioRecordInitError(errorMessage: String?) {
                    Log.e(tag, "AudioRecord init error: $errorMessage")
                }
                override fun onWebRtcAudioRecordStartError(
                    errorCode: JavaAudioDeviceModule.AudioRecordStartErrorCode?,
                    errorMessage: String?
                ) {
                    Log.e(tag, "AudioRecord start error ($errorCode): $errorMessage")
                }
                override fun onWebRtcAudioRecordError(errorMessage: String?) {
                    Log.e(tag, "AudioRecord error: $errorMessage")
                }
            })
            .setAudioTrackErrorCallback(object : JavaAudioDeviceModule.AudioTrackErrorCallback {
                override fun onWebRtcAudioTrackInitError(errorMessage: String?) {
                    Log.e(tag, "AudioTrack init error: $errorMessage")
                }
                override fun onWebRtcAudioTrackStartError(
                    errorCode: JavaAudioDeviceModule.AudioTrackStartErrorCode?,
                    errorMessage: String?
                ) {
                    Log.e(tag, "AudioTrack start error ($errorCode): $errorMessage")
                }
                override fun onWebRtcAudioTrackError(errorMessage: String?) {
                    Log.e(tag, "AudioTrack error: $errorMessage")
                }
            })
            .createAudioDeviceModule()
        audioDeviceModule = adm

        val encoderFactory = DefaultVideoEncoderFactory(eglBase.eglBaseContext, true, true)
        val decoderFactory = DefaultVideoDecoderFactory(eglBase.eglBaseContext)
        factory = PeerConnectionFactory.builder()
            .setAudioDeviceModule(adm)
            .setVideoEncoderFactory(encoderFactory)
            .setVideoDecoderFactory(decoderFactory)
            .createPeerConnectionFactory()

        val f = factory ?: return
        val audioConstraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("googEchoCancellation", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("googNoiseSuppression", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("googAutoGainControl", "true"))
        }
        adm.setMicrophoneMute(false)
        adm.setSpeakerMute(false)
        localAudioSource = f.createAudioSource(audioConstraints)
        localAudioTrack = f.createAudioTrack("bm_audio_$myUid", localAudioSource)?.apply {
            setEnabled(true)
            setVolume(1.5)
        }

        if (isVideoCall) {
            startCameraTrack(renegotiate = false)
        }
    }

    private fun startCameraTrack(renegotiate: Boolean = true) {
        val f = factory ?: return
        runCatching {
            val enumerator = Camera2Enumerator(context)
            val deviceName = enumerator.deviceNames.firstOrNull { enumerator.isFrontFacing(it) }
                ?: enumerator.deviceNames.firstOrNull()
                ?: return
            val isFront = enumerator.isFrontFacing(deviceName)
            val capturer = enumerator.createCapturer(deviceName, null) ?: return
            stopActiveCapturers()
            val helper = SurfaceTextureHelper.create("bm_cam_thread", eglBase.eglBaseContext)
            val vSource = cameraVideoSource ?: f.createVideoSource(false).also { cameraVideoSource = it }
            capturer.initialize(helper, context.applicationContext, vSource.capturerObserver)
            capturer.startCapture(640, 480, 24)
            localVideoCapturer = capturer
            surfaceTextureHelper = helper

            val camTrack = localCameraTrack ?: f.createVideoTrack("bm_cam_$myUid", vSource).also {
                localCameraTrack = it
            }
            camTrack.setEnabled(true)
            _localVideoTrack.value = camTrack
            _isFrontCamera.value = isFront
            _isCameraOn.value = true
            _isScreenSharing.value = false
            attachOrReplaceVideoTrack(camTrack, renegotiate = renegotiate)
        }.onFailure {
            Log.e(tag, "Camera start failed", it)
        }
    }

    fun startScreenShare(resultCode: Int, data: Intent) {
        val f = factory ?: return
        scope.launch {
            _connectionLabel.value = "স্ক্রিন শেয়ার শুরু হচ্ছে..."
            CallForegroundService.start(context, "Screen Sharing", isVideo = true, isScreenShare = true)
            // Wait until Android 14+ foreground service finishes startForeground with MEDIA_PROJECTION type
            val ready = withTimeoutOrNull(2500L) {
                CallForegroundService.mediaProjectionReady.first { it }
            } ?: false
            if (!ready) {
                Log.w(tag, "MediaProjection foreground service not ready in time; attempting capture anyway")
            }

            runCatching {
                val capturer = ScreenCapturerAndroid(data, object : MediaProjection.Callback() {
                    override fun onStop() {
                        scope.launch { stopScreenShare() }
                    }
                })
                stopActiveCapturers()
                val helper = SurfaceTextureHelper.create("bm_screen_thread", eglBase.eglBaseContext)
                val sSource = screenVideoSource ?: f.createVideoSource(true).also { screenVideoSource = it }
                capturer.initialize(helper, context.applicationContext, sSource.capturerObserver)
                val metrics = context.resources.displayMetrics
                val rawW = metrics.widthPixels.coerceAtLeast(360)
                val rawH = metrics.heightPixels.coerceAtLeast(640)
                val maxEdge = 720f
                val scale = (maxEdge / maxOf(rawW, rawH).toFloat()).coerceAtMost(1f)
                val captureW = ((rawW * scale).toInt() / 2 * 2).coerceAtLeast(360)
                val captureH = ((rawH * scale).toInt() / 2 * 2).coerceAtLeast(480)
                capturer.startCapture(captureW, captureH, 15)
                screenCapturer = capturer
                surfaceTextureHelper = helper

                val sTrack = localScreenTrack ?: f.createVideoTrack("bm_screen_$myUid", sSource).also {
                    localScreenTrack = it
                }
                sTrack.setEnabled(true)
                _localVideoTrack.value = sTrack
                _isScreenSharing.value = true
                _isCameraOn.value = true
                _connectionLabel.value = "স্ক্রিন শেয়ারিং চলছে"
                attachOrReplaceVideoTrack(sTrack, renegotiate = true)
                socialRepo.setScreenSharingUid(callId, myUid)
            }.onFailure { err ->
                Log.e(tag, "Screen share failed", err)
                _connectionLabel.value = "স্ক্রিন শেয়ার চালু হয়নি"
                _isScreenSharing.value = false
                CallForegroundService.start(context, if (isVideoCall) "Video Call" else "Audio Call", isVideo = isVideoCall, isScreenShare = false)
            }
        }
    }

    fun stopScreenShare() {
        if (!_isScreenSharing.value) return
        _isScreenSharing.value = false
        scope.launch { socialRepo.setScreenSharingUid(callId, "") }
        if (isVideoCall) {
            startCameraTrack(renegotiate = true)
            CallForegroundService.start(context, "Video Call", isVideo = true, isScreenShare = false)
        } else {
            stopActiveCapturers()
            localScreenTrack?.setEnabled(false)
            _localVideoTrack.value = null
            _isCameraOn.value = false
            videoSenders.values.forEach { sender -> runCatching { sender.setTrack(null, false) } }
            CallForegroundService.start(context, "Audio Call", isVideo = false, isScreenShare = false)
        }
    }

    private fun attachOrReplaceVideoTrack(track: VideoTrack, renegotiate: Boolean) {
        peerConnections.forEach { (peerUid, pc) ->
            val existingSender = videoSenders[peerUid]
            var needsOffer = false
            if (existingSender != null) {
                runCatching {
                    existingSender.setTrack(track, true)
                    needsOffer = renegotiate
                }
            } else {
                val created = runCatching { pc.addTrack(track, listOf("bm_stream_$myUid")) }.getOrNull()
                if (created != null) {
                    videoSenders[peerUid] = created
                    needsOffer = renegotiate
                }
            }
            if (needsOffer && pc.signalingState() == PeerConnection.SignalingState.STABLE) {
                createAndSendOffer(peerUid, pc)
            }
        }
    }

    fun toggleMute() {
        val next = !_isMuted.value
        _isMuted.value = next
        localAudioTrack?.setEnabled(!next)
        audioDeviceModule?.setMicrophoneMute(next)
        runCatching { audioManager?.isMicrophoneMute = next }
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
            startCameraTrack(renegotiate = true)
            CallForegroundService.start(context, "Video Call", isVideo = true, isScreenShare = false)
        } else {
            _localVideoTrack.value?.setEnabled(next)
        }
    }

    fun flipCamera() {
        (localVideoCapturer as? CameraVideoCapturer)?.switchCamera(object : CameraVideoCapturer.CameraSwitchHandler {
            override fun onCameraSwitchDone(isFrontCamera: Boolean) {
                _isFrontCamera.value = isFrontCamera
            }
            override fun onCameraSwitchError(errorDescription: String?) {
                Log.w(tag, "Camera switch error: $errorDescription")
            }
        })
    }

    private fun requestAudioFocus() {
        val mgr = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setOnAudioFocusChangeListener { }
                    .build()
                audioFocusRequest = req
                mgr.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                mgr.requestAudioFocus(null, AudioManager.STREAM_VOICE_CALL, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            }
        }
    }

    private fun configureAudio(speaker: Boolean) {
        val mgr = audioManager ?: return
        runCatching {
            mgr.mode = AudioManager.MODE_IN_COMMUNICATION
            mgr.isMicrophoneMute = _isMuted.value
            val maxVol = mgr.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL)
            val curVol = mgr.getStreamVolume(AudioManager.STREAM_VOICE_CALL)
            if (maxVol > 0 && curVol == 0) {
                mgr.setStreamVolume(
                    AudioManager.STREAM_VOICE_CALL,
                    (maxVol * 0.7f).toInt().coerceAtLeast(1),
                    0
                )
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val devices = mgr.availableCommunicationDevices
                val preferred = if (speaker) {
                    devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
                } else {
                    devices.firstOrNull {
                        it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                            it.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                            it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET
                    } ?: devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE }
                }
                if (preferred != null) {
                    mgr.setCommunicationDevice(preferred)
                }
            }
            @Suppress("DEPRECATION")
            mgr.isSpeakerphoneOn = speaker
            audioDeviceModule?.setSpeakerMute(false)
            audioDeviceModule?.setMicrophoneMute(_isMuted.value)
        }.onFailure { Log.w(tag, "Audio routing failed", it) }
    }

    private fun handleRemoteTrack(peerUid: String, track: org.webrtc.MediaStreamTrack?) {
        when (track) {
            is VideoTrack -> {
                track.setEnabled(true)
                scope.launch {
                    _remoteVideoTracks.value = _remoteVideoTracks.value + (peerUid to track)
                }
            }
            is AudioTrack -> {
                track.setEnabled(true)
                track.setVolume(2.0)
                remoteAudioTracks[peerUid] = track
            }
        }
    }

    private fun drainPendingIce(peerUid: String, pc: PeerConnection) {
        val list = pendingRemoteIce.remove(peerUid) ?: return
        list.forEach { ice ->
            runCatching { pc.addIceCandidate(ice) }
        }
    }

    private fun getOrCreatePeer(peerUid: String): PeerConnection {
        peerConnections[peerUid]?.let { return it }
        val rtcConfig = PeerConnection.RTCConfiguration(iceServers).apply {
            sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
            continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY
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
                        PeerConnection.IceConnectionState.COMPLETED -> {
                            configureAudio(_isSpeakerOn.value)
                            remoteAudioTracks.values.forEach {
                                it.setEnabled(true)
                                it.setVolume(2.0)
                            }
                            _connectionLabel.value = if (_isScreenSharing.value) "স্ক্রিন শেয়ারিং চলছে" else "সংযুক্ত ✓"
                        }
                        PeerConnection.IceConnectionState.DISCONNECTED -> _connectionLabel.value = "পুনঃসংযোগ হচ্ছে..."
                        PeerConnection.IceConnectionState.FAILED -> _connectionLabel.value = "নেটওয়ার্ক সমস্যা (WiFi/ডেটা পরিবর্তন করুন)"
                        else -> Unit
                    }
                }
            }

            override fun onTrack(transceiver: RtpTransceiver?) {
                handleRemoteTrack(peerUid, transceiver?.receiver?.track())
            }

            override fun onAddTrack(receiver: RtpReceiver?, streams: Array<out MediaStream>?) {
                handleRemoteTrack(peerUid, receiver?.track())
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
        _localVideoTrack.value?.let { vTrack ->
            val sender = pc.addTrack(vTrack, listOf("bm_stream_$myUid"))
            if (sender != null) videoSenders[peerUid] = sender
        }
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
                pc.setLocalDescription(object : SimpleSdpObserver() {
                    override fun onSetSuccess() {
                        scope.launch { socialRepo.writeOffer(callId, myUid, peerUid, desc.description) }
                    }
                    override fun onSetFailure(error: String?) {
                        Log.e(tag, "setLocalDescription(OFFER) failed for $peerUid: $error")
                    }
                }, desc)
            }
            override fun onCreateFailure(error: String?) {
                Log.e(tag, "createOffer failed for $peerUid: $error")
            }
        }, constraints)
    }

    private fun listenToSignaling() {
        signalingJobs += scope.launch {
            socialRepo.observeOffersFor(callId, myUid).collect { offers ->
                offers.forEach { (id, fromUid, sdp) ->
                    if (seenOffers.add("$id:${sdp.hashCode()}")) {
                        val pc = getOrCreatePeer(fromUid)
                        // Handle SDP glare politely by checking signalingState
                        if (pc.signalingState() != PeerConnection.SignalingState.STABLE && myUid < fromUid) {
                            return@forEach
                        }
                        pc.setRemoteDescription(object : SimpleSdpObserver() {
                            override fun onSetSuccess() {
                                drainPendingIce(fromUid, pc)
                                val constraints = MediaConstraints().apply {
                                    mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
                                    mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", "true"))
                                }
                                pc.createAnswer(object : SimpleSdpObserver() {
                                    override fun onCreateSuccess(answer: SessionDescription) {
                                        pc.setLocalDescription(object : SimpleSdpObserver() {
                                            override fun onSetSuccess() {
                                                scope.launch { socialRepo.writeAnswer(callId, myUid, fromUid, answer.description) }
                                            }
                                            override fun onSetFailure(error: String?) {
                                                Log.e(tag, "setLocalDescription(ANSWER) failed for $fromUid: $error")
                                            }
                                        }, answer)
                                    }
                                    override fun onCreateFailure(error: String?) {
                                        Log.e(tag, "createAnswer failed for $fromUid: $error")
                                    }
                                }, constraints)
                            }
                            override fun onSetFailure(error: String?) {
                                Log.e(tag, "setRemoteDescription(OFFER) failed: $error")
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
                        if (pc.signalingState() == PeerConnection.SignalingState.HAVE_LOCAL_OFFER) {
                            pc.setRemoteDescription(object : SimpleSdpObserver() {
                                override fun onSetSuccess() {
                                    drainPendingIce(fromUid, pc)
                                }
                                override fun onSetFailure(error: String?) {
                                    Log.e(tag, "setRemoteDescription(ANSWER) failed: $error")
                                }
                            }, SessionDescription(SessionDescription.Type.ANSWER, sdp))
                        }
                    }
                }
            }
        }

        signalingJobs += scope.launch {
            socialRepo.observeIceCandidatesFor(callId, myUid).collect { candidates ->
                candidates.forEach { ice ->
                    if (ice.id.isNotBlank() && seenIceIds.add(ice.id)) {
                        val pc = getOrCreatePeer(ice.fromUid)
                        val candidate = IceCandidate(ice.sdpMid, ice.sdpMLineIndex, ice.candidate)
                        if (pc.remoteDescription != null) {
                            runCatching { pc.addIceCandidate(candidate) }
                        } else {
                            pendingRemoteIce.getOrPut(ice.fromUid) { mutableListOf() }.add(candidate)
                        }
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
        pendingRemoteIce.clear()
        remoteAudioTracks.clear()
        videoSenders.clear()
        peerConnections.values.forEach { runCatching { it.close(); it.dispose() } }
        peerConnections.clear()
        runCatching { localCameraTrack?.dispose() }
        localCameraTrack = null
        runCatching { localScreenTrack?.dispose() }
        localScreenTrack = null
        _localVideoTrack.value = null
        _remoteVideoTracks.value = emptyMap()
        runCatching { cameraVideoSource?.dispose() }
        cameraVideoSource = null
        runCatching { screenVideoSource?.dispose() }
        screenVideoSource = null
        runCatching { localAudioTrack?.dispose() }
        localAudioTrack = null
        runCatching { localAudioSource?.dispose() }
        localAudioSource = null
        runCatching { factory?.dispose() }
        factory = null
        runCatching { audioDeviceModule?.release() }
        audioDeviceModule = null
        runCatching { eglBase.release() }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                audioManager?.clearCommunicationDevice()
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { audioManager?.abandonAudioFocusRequest(it) }
            }
            audioManager?.mode = AudioManager.MODE_NORMAL
        }
        scope.cancel()
    }

    private open class SimpleSdpObserver : SdpObserver {
        override fun onCreateSuccess(desc: SessionDescription) = Unit
        override fun onSetSuccess() = Unit
        override fun onCreateFailure(error: String?) = Unit
        override fun onSetFailure(error: String?) = Unit
    }
}
