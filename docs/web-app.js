// Bangla Master Interactive Web App (mirrors Android app + connects to same Firebase when configured)
const cfg = window.BANGLA_MASTER_CONFIG || {};
const APK_URL = cfg.apkDownloadUrl || "https://github.com/mahi3754747-hue/Bangla-Master/releases/latest/download/Bangla-Master.apk";
const OWNER_EMAILS = (cfg.ownerEmails || ["mahi3754747@gmail.com"]).map((e) => e.toLowerCase());

// State (local preview fallback + live Firestore sync when cfg.firebase is set)
const state = {
  tab: "home",
  user: null,
  isAdmin: false,
  isOwner: false,
  firebaseReady: false,
  db: null,
  auth: null,
  fsMod: null,
  authMod: null,
  walletBalance: 0,
  depositBalance: 0,
  winningBalance: 0,
  settings: {
    bkashNumber: "017XXXXXXXX",
    nagadNumber: "017XXXXXXXX",
    rocketNumber: "017XXXXXXXX",
    minWithdraw: 100,
    winnersTickerText: "Booyah by BM_RAFI_YT • PRO_TANVIR • RX_APURBO_69 • Daily Free Spin LIVE!"
  },
  modes: [
    { id: "br_match", title: "BR Match", subtitle: "Full Map Bermuda • High Prize" },
    { id: "cs_match", title: "Clash Squad", subtitle: "4v4 / 2v2 Fast Action" },
    { id: "lone_wolf", title: "Lone Wolf", subtitle: "1v1 Headshot Challenge" },
    { id: "grand_tour", title: "Grand Tour", subtitle: "Weekly Mega Prize Pool" }
  ],
  tournaments: [
    { id: "ff_cs_101", title: "FF CS MATCH #101", matchType: "Solo", mapName: "Bermuda", scheduleLabel: "Today, 08:00 PM", prizePool: 500, perKill: 15, entryFee: 30, filledSlots: 38, totalSlots: 48 },
    { id: "bermuda_sq_202", title: "BERMUDA SQUAD #202", matchType: "Squad", mapName: "Bermuda", scheduleLabel: "Today, 09:30 PM", prizePool: 1200, perKill: 25, entryFee: 100, filledSlots: 42, totalSlots: 48 },
    { id: "cs_duo_304", title: "CLASH SQUAD DUO #304", matchType: "Duo", mapName: "Nexterra", scheduleLabel: "Tonight, 10:15 PM", prizePool: 800, perKill: 20, entryFee: 50, filledSlots: 26, totalSlots: 32 }
  ],
  registrations: [],
  leaderboard: [
    { displayName: "BM_RAFI_YT", totalMatches: 142, totalEarnings: 8450, badges: ["V_BADGE"] },
    { displayName: "PRO_TANVIR", totalMatches: 110, totalEarnings: 6120, badges: ["PRO_BADGE"] },
    { displayName: "RX_APURBO_69", totalMatches: 89, totalEarnings: 4900, badges: ["TOP_FRAGGER"] }
  ],
  supportMessages: [
    { senderRole: "ADMIN", text: "স্বাগতম Bangla Master সাপোর্টে! যেকোনো সমস্যা হলে এখানে লিখুন।" }
  ]
};

const appContent = document.getElementById("appContent");
const topWalletBalance = document.getElementById("topWalletBalance");
const authStatusText = document.getElementById("authStatusText");
const authActionBtn = document.getElementById("authActionBtn");
const modalBackdrop = document.getElementById("modalBackdrop");
const modalTitle = document.getElementById("modalTitle");
const modalBody = document.getElementById("modalBody");
const toastEl = document.getElementById("toast");

// Helpers
function showToast(msg) {
  if (!toastEl) return;
  toastEl.textContent = msg;
  toastEl.classList.remove("hidden");
  clearTimeout(showToast._t);
  showToast._t = setTimeout(() => toastEl.classList.add("hidden"), 2800);
}

function openModal(title, html) {
  modalTitle.textContent = title;
  modalBody.innerHTML = html;
  modalBackdrop.classList.remove("hidden");
}
function closeModal() {
  modalBackdrop.classList.add("hidden");
}
document.getElementById("modalCloseBtn")?.addEventListener("click", closeModal);
modalBackdrop?.addEventListener("click", (e) => {
  if (e.target === modalBackdrop) closeModal();
});

// Theme toggle
const savedTheme = localStorage.getItem("bm_theme") || "light";
document.documentElement.dataset.theme = savedTheme;
document.getElementById("themeToggleBtn")?.addEventListener("click", () => {
  const next = document.documentElement.dataset.theme === "dark" ? "light" : "dark";
  document.documentElement.dataset.theme = next;
  localStorage.setItem("bm_theme", next);
  document.getElementById("themeToggleBtn").textContent = next === "dark" ? "☀️" : "🌙";
});

// Optional Live Firebase Web SDK Initialization (activated once FIREBASE_WEB_CONFIG_JSON secret is set)
async function initFirebaseIfConfigured() {
  if (!cfg.firebase || !cfg.firebase.apiKey) {
    authStatusText.textContent = "ওয়েব প্রিভিউ মোড — লাইভ লগইন ও ডাটাবেস চালুর জন্য APK ব্যবহার করুন বা Firebase Web Config যোগ করুন।";
    authActionBtn.textContent = "APK নিন";
    authActionBtn.onclick = () => { window.location.href = APK_URL; };
    return;
  }
  try {
    const [appMod, authMod, fsMod] = await Promise.all([
      import("https://www.gstatic.com/firebasejs/11.0.1/firebase-app.js"),
      import("https://www.gstatic.com/firebasejs/11.0.1/firebase-auth.js"),
      import("https://www.gstatic.com/firebasejs/11.0.1/firebase-firestore.js")
    ]);
    const fbApp = appMod.initializeApp(cfg.firebase);
    const auth = authMod.getAuth(fbApp);
    const db = cfg.databaseId ? fsMod.getFirestore(fbApp, cfg.databaseId) : fsMod.getFirestore(fbApp);

    state.firebaseReady = true;
    state.auth = auth;
    state.db = db;
    state.authMod = authMod;
    state.fsMod = fsMod;

    authMod.onAuthStateChanged(auth, async (user) => {
      state.user = user;
      const email = (user?.email || "").toLowerCase();
      state.isOwner = OWNER_EMAILS.includes(email);
      state.isAdmin = state.isOwner;
      if (user) {
        authStatusText.textContent = `Logged in: ${user.displayName || user.email}`;
        authActionBtn.textContent = "Sign Out";
        authActionBtn.onclick = () => authMod.signOut(auth);
        await syncUserData(user.uid, email);
      } else {
        authStatusText.textContent = "লাইভ ম্যাচ ও ওয়ালেট ব্যবহার করতে Google দিয়ে Sign In করুন।";
        authActionBtn.textContent = "Google Login";
        authActionBtn.onclick = async () => {
          try {
            const provider = new authMod.GoogleAuthProvider();
            await authMod.signInWithPopup(auth, provider);
          } catch (err) {
            showToast(err?.message || "Sign in failed");
          }
        };
      }
      render();
    });
  } catch (err) {
    console.warn("Firebase web init skipped:", err);
  }
}

async function syncUserData(uid, email) {
  const { db, fsMod } = state;
  if (!db || !fsMod) return;
  try {
    const userSnap = await fsMod.getDoc(fsMod.doc(db, "users", uid));
    if (userSnap.exists()) {
      const d = userSnap.data();
      state.walletBalance = d.walletBalance || 0;
      state.depositBalance = d.depositBalance || 0;
      state.winningBalance = d.winningBalance || 0;
      topWalletBalance.textContent = `৳${state.walletBalance}`;
    }
    const settingsSnap = await fsMod.getDoc(fsMod.doc(db, "appConfig", "settings"));
    if (settingsSnap.exists()) state.settings = { ...state.settings, ...settingsSnap.data() };
    if (!state.isOwner && email) {
      const roleSnap = await fsMod.getDoc(fsMod.doc(db, "adminRoles", email));
      state.isAdmin = roleSnap.exists() && roleSnap.data().active === true;
    }
    const tourSnap = await fsMod.getDocs(fsMod.collection(db, "tournaments"));
    if (!tourSnap.empty) state.tournaments = tourSnap.docs.map((d) => ({ id: d.id, ...d.data() }));
    const boardSnap = await fsMod.getDocs(fsMod.collection(db, "publicLeaderboard"));
    if (!boardSnap.empty) {
      state.leaderboard = boardSnap.docs.map((d) => d.data())
        .sort((a, b) => (b.totalEarnings || 0) - (a.totalEarnings || 0))
        .slice(0, 10);
    }
    const regSnap = await fsMod.getDocs(fsMod.collection(db, "users", uid, "registrations"));
    state.registrations = regSnap.docs.map((d) => d.data());
  } catch (e) {
    console.warn("Sync error:", e);
  }
}

// Render Views
function render() {
  topWalletBalance.textContent = `৳${state.walletBalance}`;
  document.querySelectorAll(".bottom-nav .nav-item").forEach((el) => {
    el.classList.toggle("active", el.dataset.tab === state.tab);
  });

  if (state.tab === "home") renderHome();
  else if (state.tab === "matches") renderMyMatches();
  else if (state.tab === "results") renderResults();
  else if (state.tab === "profile") renderProfile();
}

function renderHome() {
  appContent.innerHTML = `
    <div class="card ticker-card">🏆 ${state.settings.winnersTickerText}</div>

    <div class="dual-banner">
      <a class="tile-btn tile-apk" href="${APK_URL}">
        <span>📲 Download APK</span>
        <small>Mobile App • v1.5</small>
      </a>
      <button type="button" class="tile-btn tile-spin" id="openSpinBtn">
        <span>🎡 Daily Free Spin</span>
        <small>জিতে নিন ৳50 পর্যন্ত</small>
      </button>
    </div>

    <div>
      <h2 class="section-heading">Game Modes</h2>
      <div class="modes-grid">
        ${state.modes.map((m) => `
          <button type="button" class="mode-card" data-mode="${m.title}">
            <strong>${m.title}</strong>
            <span>${m.subtitle}</span>
          </button>
        `).join("")}
      </div>
    </div>

    <div>
      <h2 class="section-heading">Available Matches</h2>
      <div style="display:flex;flex-direction:column;gap:10px;">
        ${state.tournaments.map((t) => `
          <div class="match-item">
            <div class="row-between">
              <strong>${t.title}</strong>
              <span class="badge">${t.matchType || "Squad"}</span>
            </div>
            <small style="color:var(--muted);">🕒 ${t.scheduleLabel || "Today"} • ${t.mapName || "Bermuda"}</small>
            <div class="stats-3">
              <div><span style="color:var(--muted)">Prize</span><strong style="color:var(--teal)">৳${t.prizePool}</strong></div>
              <div><span style="color:var(--muted)">Per Kill</span><strong>৳${t.perKill}</strong></div>
              <div><span style="color:var(--muted)">Entry</span><strong>৳${t.entryFee}</strong></div>
            </div>
            <button type="button" class="btn-primary js-join-match" data-tid="${t.id}">Join Match (${t.filledSlots || 0}/${t.totalSlots || 48})</button>
          </div>
        `).join("")}
      </div>
    </div>
  `;

  document.getElementById("openSpinBtn")?.addEventListener("click", openSpinModal);
  document.querySelectorAll(".js-join-match").forEach((btn) => {
    btn.addEventListener("click", () => {
      if (!state.user) {
        showToast("ম্যাচে জয়েন করতে আগে Google Login করুন অথবা APK ইনস্টল করুন।");
      } else {
        showToast("লাইভ ম্যাচ এন্ট্রি Android APK-তে ফুল সাপোর্টেড — দ্রুত যোগ হতে APK ডাউনলোড করুন।");
      }
    });
  });
}

function renderMyMatches() {
  if (!state.registrations.length) {
    appContent.innerHTML = `
      <div class="card" style="text-align:center;padding:28px 18px;">
        <div style="font-size:38px;">📅</div>
        <h2 style="margin-top:8px;">কোনো জয়েন করা ম্যাচ নেই</h2>
        <p style="color:var(--muted);font-size:13.5px;margin:6px 0 14px;">Home ট্যাব থেকে ম্যাচে জয়েন করুন, Room ID ও পাসওয়ার্ড এখানে দেখাবে।</p>
        <button type="button" class="btn-primary" id="goHomeFromMatches">ম্যাচ দেখুন</button>
      </div>
    `;
    document.getElementById("goHomeFromMatches")?.addEventListener("click", () => {
      state.tab = "home";
      render();
    });
    return;
  }
  appContent.innerHTML = state.registrations.map((r) => `
    <div class="match-item">
      <div class="row-between">
        <strong>${r.tournamentTitle}</strong>
        <span class="badge badge-green">${r.status}</span>
      </div>
      <small style="color:var(--muted);">Slot #${r.slotNumber} • IGN: ${r.ign}</small>
      ${r.roomId ? `<div class="badge">Room ID: ${r.roomId} | Pass: ${r.roomPassword || "—"}</div>` : ""}
    </div>
  `).join("");
}

function renderResults() {
  appContent.innerHTML = `
    <div class="card">
      <h2 class="section-heading">🏆 Top Earners Leaderboard</h2>
      <div style="display:flex;flex-direction:column;gap:8px;">
        ${state.leaderboard.map((p, idx) => `
          <div class="row-between" style="padding:10px;border-radius:12px;background:var(--surface-alt);">
            <div>
              <strong>#${idx + 1} ${p.displayName || "Player"}</strong>
              <div style="font-size:12px;color:var(--muted);">Matches: ${p.totalMatches || 0}</div>
            </div>
            <strong style="color:var(--teal);font-family:Orbitron,sans-serif;">৳${p.totalEarnings || 0}</strong>
          </div>
        `).join("")}
      </div>
    </div>
  `;
}

function renderProfile() {
  appContent.innerHTML = `
    <div class="card row-between">
      <div>
        <strong>${state.user?.displayName || "Bangla Master Player"}</strong>
        <div style="font-size:12px;color:var(--muted);">${state.user?.email || "Web Browser Edition"}</div>
      </div>
      <span class="badge badge-green">৳${state.walletBalance}</span>
    </div>

    <div class="menu-list">
      <button type="button" class="menu-item" id="btnAddMoney">
        <span class="menu-ico" style="background:#f97316;">💳</span>
        <div><strong>Add Money (bKash / Nagad / Rocket)</strong><small>Auto SMS TrxID verification</small></div>
        <span class="menu-arrow">›</span>
      </button>
      <button type="button" class="menu-item" id="btnWithdraw">
        <span class="menu-ico" style="background:#10b981;">🏦</span>
        <div><strong>Withdraw Winnings</strong><small>Min ৳${state.settings.minWithdraw} instant payout</small></div>
        <span class="menu-arrow">›</span>
      </button>
      <button type="button" class="menu-item" id="btnSupportChat">
        <span class="menu-ico" style="background:#06b6d4;">💬</span>
        <div><strong>Live Support Chat</strong><small>সরাসরি অ্যাডমিনের সাথে কথা বলুন</small></div>
        <span class="menu-arrow">›</span>
      </button>
      ${state.isAdmin ? `
      <button type="button" class="menu-item" id="btnAdminPanel">
        <span class="menu-ico" style="background:#7c3aed;">🛡️</span>
        <div><strong>Admin Control Panel ${state.isOwner ? "(Owner)" : ""}</strong><small>Payment numbers, SMS Auto &amp; Admin Mode</small></div>
        <span class="menu-arrow">›</span>
      </button>` : ""}
      <a class="menu-item" href="${APK_URL}">
        <span class="menu-ico" style="background:#0f62fe;">📲</span>
        <div><strong>Download Android APK (v1.4)</strong><small>Full mobile app (~12 MB fast install)</small></div>
        <span class="menu-arrow">›</span>
      </a>
      <a class="menu-item" href="./index.html">
        <span class="menu-ico" style="background:#475569;">🌐</span>
        <div><strong>Official Landing Page</strong><small>Return to APK &amp; Web selector</small></div>
        <span class="menu-arrow">›</span>
      </a>
    </div>
  `;

  document.getElementById("btnAddMoney")?.addEventListener("click", openAddMoneyModal);
  document.getElementById("btnWithdraw")?.addEventListener("click", openWithdrawModal);
  document.getElementById("btnSupportChat")?.addEventListener("click", openSupportModal);
  document.getElementById("btnAdminPanel")?.addEventListener("click", openAdminModal);
}

// Add Money modal with exact cropped bKash/Nagad/Rocket logos + per-method Admin numbers
function openAddMoneyModal() {
  let method = "bKash";
  const getNum = (m) => m === "bKash" ? state.settings.bkashNumber : m === "Nagad" ? state.settings.nagadNumber : state.settings.rocketNumber;
  openModal("Add Money (Auto TrxID Verify)", `
    <div class="pay-picker">
      <button type="button" class="pay-opt selected" data-m="bKash"><img src="./assets/logo_bkash.png" alt="bKash" /><span>bKash</span></button>
      <button type="button" class="pay-opt" data-m="Nagad"><img src="./assets/logo_nagad.png" alt="Nagad" /><span>Nagad</span></button>
      <button type="button" class="pay-opt" data-m="Rocket"><img src="./assets/logo_rocket.png" alt="Rocket" /><span>Rocket</span></button>
    </div>
    <div class="card" style="background:var(--surface-alt);margin-bottom:10px;">
      <small id="payMethodLabel">bKash Send Money Number</small>
      <div class="row-between">
        <strong id="payAdminNum" style="font-size:18px;">${getNum(method)}</strong>
        <button type="button" class="badge" id="copyAdminNumBtn" style="border:none;cursor:pointer;">Copy</button>
      </div>
    </div>
    <div class="field"><label>Amount (৳)</label><input id="depAmt" type="number" class="input" placeholder="100" value="100" /></div>
    <div class="field"><label>Transaction ID (TrxID)</label><input id="depTrx" type="text" class="input" placeholder="e.g. BL74K92MPX" /></div>
    <button type="button" class="btn-primary" id="submitDepBtn">পেমেন্ট ভেরিফাই করুন</button>
  `);

  document.querySelectorAll(".pay-opt").forEach((b) => {
    b.addEventListener("click", () => {
      document.querySelectorAll(".pay-opt").forEach((x) => x.classList.remove("selected"));
      b.classList.add("selected");
      method = b.dataset.m;
      document.getElementById("payMethodLabel").textContent = `${method} Send Money Number`;
      document.getElementById("payAdminNum").textContent = getNum(method);
    });
  });
  document.getElementById("copyAdminNumBtn")?.addEventListener("click", () => {
    navigator.clipboard?.writeText(getNum(method));
    showToast(`${method} নম্বর কপি হয়েছে!`);
  });
  document.getElementById("submitDepBtn")?.addEventListener("click", async () => {
    const amount = Number(document.getElementById("depAmt").value || 0);
    const trx = (document.getElementById("depTrx").value || "").trim().toUpperCase();
    if (amount < 10 || trx.length < 6) {
      showToast("সঠিক Amount ও কমপক্ষে ৬ অক্ষরের TrxID লিখুন।");
      return;
    }
    if (!state.firebaseReady || !state.user) {
      showToast("অটো SMS TrxID ভেরিফাই চালাতে Google Login করুন বা Android APK ব্যবহার করুন।");
      return;
    }
    try {
      const { db, fsMod } = state;
      const smsRef = fsMod.doc(db, "paymentSmsInbox", trx);
      const snap = await fsMod.getDoc(smsRef);
      if (!snap.exists()) {
        showToast("এই TrxID অ্যাডমিনের পেমেন্ট মেসেজে পাওয়া যায়নি!");
        return;
      }
      const d = snap.data();
      if (d.claimed) {
        showToast("এই TrxID আগেই ব্যবহার করা হয়েছে!");
        return;
      }
      if (d.method !== method || Number(d.amount) !== amount) {
        showToast(`তথ্য মেলেনি! (${d.method} • ৳${d.amount})`);
        return;
      }
      showToast("TrxID মিলেছে! নিশ্চিত করতে Android APK থেকে কনফার্ম করুন।");
    } catch (e) {
      showToast(e?.message || "Verification failed");
    }
  });
}

function openWithdrawModal() {
  openModal("Withdraw Winnings", `
    <div class="field"><label>Method</label>
      <select id="wdMethod" class="input"><option>bKash</option><option>Nagad</option><option>Rocket</option></select>
    </div>
    <div class="field"><label>Receiver Number</label><input id="wdNum" type="tel" class="input" placeholder="017XXXXXXXX" /></div>
    <div class="field"><label>Amount (Min ৳${state.settings.minWithdraw})</label><input id="wdAmt" type="number" class="input" placeholder="100" /></div>
    <button type="button" class="btn-primary" id="submitWdBtn">Request Withdraw</button>
  `);
  document.getElementById("submitWdBtn")?.addEventListener("click", () => {
    showToast("উইথড্র রিকোয়েস্ট পাঠাতে Android APK ব্যবহার করুন অথবা Google Login করুন।");
    closeModal();
  });
}

function openSupportModal() {
  openModal("Live Support Chat", `
    <div class="chat-box" id="chatBox">
      ${state.supportMessages.map((m) => `<div class="bubble ${m.senderRole === "ADMIN" ? "admin" : "me"}">${m.text}</div>`).join("")}
    </div>
    <div class="row-between">
      <input id="chatInput" type="text" class="input" placeholder="আপনার মেসেজ লিখুন..." />
      <button type="button" class="mini-signin-btn" id="sendChatBtn" style="padding:11px 16px;">Send</button>
    </div>
  `);
  document.getElementById("sendChatBtn")?.addEventListener("click", () => {
    const inp = document.getElementById("chatInput");
    const txt = (inp?.value || "").trim();
    if (!txt) return;
    state.supportMessages.push({ senderRole: "PLAYER", text: txt });
    inp.value = "";
    openSupportModal();
  });
}

function openSpinModal() {
  const prizes = ["৳0", "৳2", "৳5", "৳10", "৳1", "৳20", "৳0", "৳50"];
  const colors = ["#334155", "#06b6d4", "#f97316", "#a855f7", "#10b981", "#ec4899", "#475569", "#f59e0b"];
  let angle = 0;

  openModal("Daily Free Spin", `
    <div class="spin-wrap">
      <canvas id="spinCanvas" width="240" height="240"></canvas>
      <strong id="spinResult">চাকা ঘুরিয়ে ফ্রি বোনাস জিতুন!</strong>
      <button type="button" class="btn-primary" id="spinGoBtn">Spin Now</button>
    </div>
  `);

  const canvas = document.getElementById("spinCanvas");
  const ctx = canvas.getContext("2d");
  function drawWheel(rot) {
    const r = 120;
    const slice = (Math.PI * 2) / prizes.length;
    ctx.clearRect(0, 0, 240, 240);
    prizes.forEach((label, i) => {
      const a0 = rot + i * slice;
      ctx.beginPath();
      ctx.moveTo(r, r);
      ctx.arc(r, r, r - 4, a0, a0 + slice);
      ctx.fillStyle = colors[i];
      ctx.fill();
      ctx.save();
      ctx.translate(r, r);
      ctx.rotate(a0 + slice / 2);
      ctx.fillStyle = "#fff";
      ctx.font = "bold 14px Hind Siliguri, sans-serif";
      ctx.textAlign = "right";
      ctx.fillText(label, r - 16, 5);
      ctx.restore();
    });
  }
  drawWheel(angle);

  document.getElementById("spinGoBtn")?.addEventListener("click", () => {
    const btn = document.getElementById("spinGoBtn");
    btn.disabled = true;
    const target = angle + Math.PI * 8 + Math.random() * Math.PI * 2;
    const start = angle;
    const t0 = performance.now();
    function step(now) {
      const p = Math.min(1, (now - t0) / 2400);
      const ease = 1 - Math.pow(1 - p, 3);
      angle = start + (target - start) * ease;
      drawWheel(angle);
      if (p < 1) requestAnimationFrame(step);
      else {
        const idx = Math.floor(((Math.PI * 2 - (angle % (Math.PI * 2))) / (Math.PI * 2)) * prizes.length) % prizes.length;
        document.getElementById("spinResult").textContent = `ফলাফল: ${prizes[idx]}! (ওয়ালেটে যোগ করতে Android APK-তে ক্লেইম করুন)`;
        btn.disabled = false;
      }
    }
    requestAnimationFrame(step);
  });
}

function openAdminModal() {
  openModal("Admin Control Panel", `
    <p style="font-size:12.5px;color:var(--muted);margin-bottom:10px;">Android APK থেকে পূর্ণ Admin Control Center (SMS Auto Listener + Owner Admin Mode) ব্যবহার করুন।</p>
    <div class="field"><label>bKash Number</label><input class="input" value="${state.settings.bkashNumber}" readonly /></div>
    <div class="field"><label>Nagad Number</label><input class="input" value="${state.settings.nagadNumber}" readonly /></div>
    <div class="field"><label>Rocket Number</label><input class="input" value="${state.settings.rocketNumber}" readonly /></div>
    <a class="btn-primary btn-blue" href="${APK_URL}">Open Full Admin in Android APK</a>
  `);
}

// Nav tab clicks
document.querySelectorAll(".bottom-nav .nav-item").forEach((el) => {
  el.addEventListener("click", () => {
    state.tab = el.dataset.tab;
    render();
  });
});
document.getElementById("topWalletBtn")?.addEventListener("click", openAddMoneyModal);

// Deep-link hash support (#matches, #leaderboard, #support)
function applyHash() {
  const h = location.hash;
  if (h === "#matches") state.tab = "home";
  else if (h === "#leaderboard") state.tab = "results";
  else if (h === "#support") {
    state.tab = "profile";
    setTimeout(openSupportModal, 120);
  }
}

applyHash();
render();
initFirebaseIfConfigured();
