(() => {
  const cfg = window.BANGLA_MASTER_CONFIG || {};
  const apkUrl = cfg.apkDownloadUrl || "https://github.com/mahi3754747-hue/Bangla-Master/releases/latest/download/Bangla-Master.apk";
  const fileName = cfg.apkFileName || "Bangla-Master.apk";

  const sampleMatches = [
    {
      title: "FF CS MATCH #101",
      type: "SOLO",
      time: "Today, 08:00 PM",
      prize: 500,
      perKill: 15,
      entry: 30,
      filled: 38,
      total: 48
    },
    {
      title: "BERMUDA SQUAD #202",
      type: "SQUAD",
      time: "Today, 09:30 PM",
      prize: 1200,
      perKill: 25,
      entry: 100,
      filled: 42,
      total: 48
    },
    {
      title: "CLASH DUO RUSH #303",
      type: "DUO",
      time: "Today, 10:15 PM",
      prize: 800,
      perKill: 20,
      entry: 60,
      filled: 28,
      total: 48
    },
    {
      title: "BR FULL MAP SOLO #404",
      type: "SOLO",
      time: "Today, 11:00 PM",
      prize: 1000,
      perKill: 20,
      entry: 40,
      filled: 31,
      total: 48
    }
  ];

  function escapeHtml(str) {
    return String(str || "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");
  }

  const matchesGrid = document.getElementById("matchesGrid");
  const filterBtns = document.querySelectorAll(".filter-pill");

  function renderMatches(filter = "ALL") {
    if (!matchesGrid) return;
    const rows = filter === "ALL"
      ? sampleMatches
      : sampleMatches.filter((m) => m.type === filter.toUpperCase());

    matchesGrid.innerHTML = rows.map((m) => {
      const left = Math.max(0, m.total - m.filled);
      const pct = Math.min(100, Math.round((m.filled / m.total) * 100));
      const badgeClass = m.type === "SQUAD" ? "match-badge squad" : m.type === "DUO" ? "match-badge duo" : "match-badge";
      return `
        <article class="match-card">
          <div class="match-head">
            <div>
              <h3 class="match-title">${escapeHtml(m.title)}</h3>
              <div class="match-time">🕒 ${escapeHtml(m.time)}</div>
            </div>
            <span class="${badgeClass}">${escapeHtml(m.type)} MATCH</span>
          </div>
          <div class="match-stats">
            <div><span class="stat-label">Prize Pool</span><span class="stat-value prize">৳${Number(m.prize).toLocaleString("en-US")}</span></div>
            <div><span class="stat-label">Per Kill</span><span class="stat-value kill">৳${Number(m.perKill).toLocaleString("en-US")}</span></div>
            <div><span class="stat-label">Entry</span><span class="stat-value entry">৳${Number(m.entry).toLocaleString("en-US")}</span></div>
          </div>
          <div class="slot-meta">
            <span>Slots: ${m.filled}/${m.total}</span>
            <span class="left-count">${left} Left!</span>
          </div>
          <div class="progress-track">
            <div class="progress-fill" style="width:${pct}%;"></div>
          </div>
          <button type="button" class="btn-gradient btn-join js-join-match">JOIN MATCH</button>
        </article>
      `;
    }).join("");

    matchesGrid.querySelectorAll(".js-join-match").forEach((btn) => {
      btn.addEventListener("click", startApkDownload);
    });
  }

  filterBtns.forEach((btn) => {
    btn.addEventListener("click", () => {
      filterBtns.forEach((b) => {
        b.classList.remove("active");
        b.setAttribute("aria-selected", "false");
      });
      btn.classList.add("active");
      btn.setAttribute("aria-selected", "true");
      renderMatches(btn.dataset.filter || "ALL");
    });
  });

  // Interactive Income Calculator with glowing slider track
  const killsRange = document.getElementById("killsRange");
  const killsCount = document.getElementById("killsCount");
  const rateSelect = document.getElementById("rateSelect");
  const calcAmount = document.getElementById("calcAmount");

  function updateCalc() {
    if (!killsRange || !rateSelect || !calcAmount) return;
    const kills = Math.max(0, Number(killsRange.value) || 0);
    const maxKills = Math.max(1, Number(killsRange.max) || 25);
    const rate = Math.max(0, Number(rateSelect.value) || 15);
    killsRange.style.setProperty("--fill", `${Math.round((kills / maxKills) * 100)}%`);
    if (killsCount) killsCount.textContent = `${kills} Kills`;
    calcAmount.textContent = `৳${(kills * rate).toLocaleString("en-US")}`;
  }
  killsRange?.addEventListener("input", updateCalc);
  rateSelect?.addEventListener("change", updateCalc);

  // Animated APK Download Progress Card + Direct Trigger
  const dlCard = document.getElementById("downloadProgressCard");
  const dlFileName = document.getElementById("dlFileName");
  const dlPercent = document.getElementById("dlPercent");
  const dlFill = document.getElementById("dlFill");
  const dlStatus = document.getElementById("dlStatus");
  const dlTimeLeft = document.getElementById("dlTimeLeft");
  const dlFallback = document.getElementById("dlFallbackLink");
  const phoneVersionChip = document.getElementById("phoneVersionChip");

  if (dlFileName) dlFileName.textContent = `File: ${fileName}`;
  if (dlFallback) dlFallback.href = apkUrl;
  if (phoneVersionChip && cfg.apkVersion) {
    phoneVersionChip.textContent = `${cfg.apkVersion} • Play Protect Safe`;
  }

  let timer = null;
  function startApkDownload() {
    if (!dlCard) {
      window.location.href = apkUrl;
      return;
    }
    dlCard.classList.remove("hidden");
    dlCard.scrollIntoView({ behavior: "smooth", block: "center" });
    if (timer) clearInterval(timer);

    const totalSec = 6;
    let pct = 0;
    if (dlFill) dlFill.style.width = "0%";
    if (dlPercent) dlPercent.textContent = "0%";
    if (dlStatus) dlStatus.textContent = "Downloading...";
    if (dlTimeLeft) dlTimeLeft.textContent = `${totalSec} sec`;

    const a = document.createElement("a");
    a.href = apkUrl;
    a.download = fileName;
    a.rel = "noopener";
    document.body.appendChild(a);
    a.click();
    a.remove();

    timer = setInterval(() => {
      pct = Math.min(100, pct + 10);
      const leftSec = Math.max(0, Math.ceil(((100 - pct) / 100) * totalSec));
      if (dlFill) dlFill.style.width = `${pct}%`;
      if (dlPercent) dlPercent.textContent = `${pct}%`;
      if (dlTimeLeft) dlTimeLeft.textContent = `${leftSec} sec`;
      if (pct >= 100) {
        clearInterval(timer);
        timer = null;
        if (dlStatus) dlStatus.textContent = "Download Started!";
      }
    }, 550);
  }

  document.querySelectorAll(".js-download-apk").forEach((el) => {
    el.addEventListener("click", startApkDownload);
  });

  // Safe DOM RupantorPay payment return handler (banglamaster://payment?transaction_id=...)
  function handlePaymentReturn() {
    const params = new URLSearchParams(window.location.search);
    const paymentState = (params.get("payment") || "").toLowerCase();
    if (paymentState !== "success" && paymentState !== "cancel") return;

    const rawTxn = (
      params.get("transaction_id") ||
      params.get("transactionId") ||
      params.get("trx_id") ||
      ""
    ).trim();
    const safeTxn = /^[A-Za-z0-9_-]{4,64}$/.test(rawTxn) ? rawTxn : "";
    const isSuccess = paymentState === "success";

    const overlay = document.createElement("div");
    overlay.setAttribute("role", "dialog");
    overlay.setAttribute("aria-modal", "true");
    Object.assign(overlay.style, {
      position: "fixed",
      inset: "0",
      zIndex: "9999",
      background: "rgba(3, 7, 18, 0.88)",
      backdropFilter: "blur(8px)",
      display: "flex",
      alignItems: "center",
      justifyContent: "center",
      padding: "20px",
    });

    const card = document.createElement("div");
    Object.assign(card.style, {
      width: "100%",
      maxWidth: "420px",
      background: "#0f172a",
      border: isSuccess ? "1px solid #22c55e88" : "1px solid #f59e0b88",
      borderRadius: "20px",
      padding: "24px",
      color: "#f8fafc",
      boxShadow: "0 20px 50px rgba(0,0,0,0.6)",
      textAlign: "center",
    });

    const title = document.createElement("h2");
    title.textContent = isSuccess ? "পেমেন্ট সম্পন্ন হয়েছে!" : "পেমেন্ট বাতিল হয়েছে";
    Object.assign(title.style, { margin: "0 0 8px", fontSize: "22px" });

    const desc = document.createElement("p");
    desc.textContent = isSuccess
      ? safeTxn
        ? "নিচের বাটনে চাপ দিলে Bangla Master অ্যাপ নিজে থেকেই পেমেন্ট যাচাই করে ওয়ালেটে টাকা যোগ করে দেবে।"
        : "পেমেন্ট সম্পন্ন হয়েছে। অ্যাপে ফিরে গিয়ে Add Money পেজে Transaction ID দিন।"
      : "কোনো টাকা কাটা হয়নি। আবার চেষ্টা করতে অ্যাপে ফিরে যান।";
    Object.assign(desc.style, { margin: "0 0 16px", fontSize: "14px", color: "#cbd5e1" });

    card.appendChild(title);
    card.appendChild(desc);

    if (safeTxn) {
      const idBox = document.createElement("div");
      Object.assign(idBox.style, {
        background: "#020617",
        border: "1px solid #334155",
        borderRadius: "12px",
        padding: "12px",
        marginBottom: "14px",
        wordBreak: "break-all",
      });
      idBox.textContent = `Transaction ID: ${safeTxn}`;
      card.appendChild(idBox);

      const copyBtn = document.createElement("button");
      copyBtn.type = "button";
      copyBtn.textContent = "ID কপি করুন";
      Object.assign(copyBtn.style, {
        width: "100%",
        padding: "12px 16px",
        marginBottom: "10px",
        borderRadius: "12px",
        border: "1px solid #38bdf866",
        background: "#0c4a6e",
        color: "#e0f2fe",
        fontWeight: "700",
        cursor: "pointer",
      });
      copyBtn.addEventListener("click", () => {
        if (navigator.clipboard?.writeText) {
          navigator.clipboard.writeText(safeTxn).then(() => { copyBtn.textContent = "কপি হয়েছে ✓"; }).catch(() => {});
        }
      });
      card.appendChild(copyBtn);
    }

    const deepLink = safeTxn
      ? `banglamaster://payment?transaction_id=${encodeURIComponent(safeTxn)}`
      : "banglamaster://payment";

    const returnBtn = document.createElement("a");
    returnBtn.href = deepLink;
    returnBtn.textContent = isSuccess && safeTxn ? "অ্যাপে ফিরে যান (Auto Verify)" : "অ্যাপে ফিরে যান";
    Object.assign(returnBtn.style, {
      display: "block",
      width: "100%",
      padding: "14px 16px",
      borderRadius: "12px",
      background: "linear-gradient(135deg, #22c55e, #0ea5e9)",
      color: "#020617",
      fontWeight: "800",
      textDecoration: "none",
      marginBottom: "10px",
    });
    card.appendChild(returnBtn);

    const closeBtn = document.createElement("button");
    closeBtn.type = "button";
    closeBtn.textContent = "বন্ধ করুন";
    Object.assign(closeBtn.style, {
      width: "100%",
      padding: "10px",
      border: "none",
      background: "transparent",
      color: "#94a3b8",
      cursor: "pointer",
    });
    closeBtn.addEventListener("click", () => overlay.remove());
    card.appendChild(closeBtn);

    overlay.appendChild(card);
    document.body.appendChild(overlay);
    if (isSuccess && safeTxn) {
      setTimeout(() => { window.location.href = deepLink; }, 900);
    }
  }

  renderMatches("ALL");
  updateCalc();
  handlePaymentReturn();
})();
