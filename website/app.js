(function () {
  const cfg = window.BM_SITE_CONFIG || {};
  const matchesGrid = document.getElementById("matchesGrid");
  const earnersList = document.getElementById("earnersList");
  const paymentsRow = document.getElementById("paymentsRow");
  const tickerTrack = document.getElementById("tickerTrack");
  const downloadCard = document.getElementById("downloadCard");
  const downloadFileLabel = document.getElementById("downloadFileLabel");
  const downloadPercent = document.getElementById("downloadPercent");
  const downloadProgressFill = document.getElementById("downloadProgressFill");
  const downloadStatus = document.getElementById("downloadStatus");
  const downloadTimeLeft = document.getElementById("downloadTimeLeft");
  const downloadNote = document.getElementById("downloadNote");
  const phoneVersionChip = document.getElementById("phoneVersionChip");
  const telegramFab = document.getElementById("telegramFab");
  const footerEmailLink = document.getElementById("footerEmailLink");

  let downloadTimer = null;

  // Bind config metadata
  if (phoneVersionChip) {
    phoneVersionChip.textContent = `v${cfg.appVersion || "2.8"} • Play Protect Safe`;
  }
  if (downloadFileLabel) {
    downloadFileLabel.textContent = `File: ${cfg.apkFileName || "Bangla-Master.apk"}`;
  }
  if (telegramFab && cfg.telegramUrl) {
    telegramFab.href = cfg.telegramUrl;
  }
  if (footerEmailLink && cfg.supportEmail) {
    footerEmailLink.href = `mailto:${cfg.supportEmail}`;
    footerEmailLink.textContent = cfg.supportEmail;
  }

  // Render Marquee Ticker (duplicated for seamless loop)
  const items = Array.isArray(cfg.marqueeItems) ? cfg.marqueeItems : [];
  if (tickerTrack && items.length) {
    const content = items.map((t) => `<span>⚡ ${t}</span>`).join("");
    tickerTrack.innerHTML = content + content;
  }

  // Render Matches with mode filtering
  function renderMatches(filterMode) {
    if (!matchesGrid) return;
    const all = Array.isArray(cfg.matches) ? cfg.matches : [];
    const list = filterMode === "ALL" ? all : all.filter((m) => m.mode === filterMode);

    if (!list.length) {
      matchesGrid.innerHTML = `<p style="text-align:center;color:#94a3b8;grid-column:1/-1;">এই মোডে এখন কোনো ম্যাচ নেই।</p>`;
      return;
    }

    matchesGrid.innerHTML = list.map((m) => {
      const filled = Math.max(0, Number(m.filledSlots) || 0);
      const total = Math.max(1, Number(m.totalSlots) || 48);
      const left = Math.max(0, total - filled);
      const pct = Math.min(100, Math.round((filled / total) * 100));
      const badgeClass = m.mode === "SQUAD" ? "match-badge squad" : m.mode === "DUO" ? "match-badge duo" : "match-badge";

      return `
        <article class="match-card">
          <div class="match-head">
            <div>
              <h3 class="match-title">${escapeHtml(m.title)}</h3>
              <div class="match-time">🕒 ${escapeHtml(m.schedule)}</div>
            </div>
            <span class="${badgeClass}">${escapeHtml(m.badge || `${m.mode} MATCH`)}</span>
          </div>
          <div class="match-stats">
            <div>
              <span class="stat-label">Prize Pool</span>
              <span class="stat-value prize">৳${Number(m.prizePool).toLocaleString("en-US")}</span>
            </div>
            <div>
              <span class="stat-label">Per Kill</span>
              <span class="stat-value kill">৳${Number(m.perKill).toLocaleString("en-US")}</span>
            </div>
            <div>
              <span class="stat-label">Entry</span>
              <span class="stat-value entry">${Number(m.entryFee) === 0 ? "FREE" : `৳${Number(m.entryFee).toLocaleString("en-US")}`}</span>
            </div>
          </div>
          <div class="slot-meta">
            <span>Slots: ${filled}/${total}</span>
            <span class="left-count">${left} Left!</span>
          </div>
          <div class="progress-track">
            <div class="progress-fill" style="width:${pct}%;"></div>
          </div>
          <button type="button" class="btn-gradient btn-join" data-join-match="${escapeHtml(m.title)}">JOIN MATCH</button>
        </article>
      `;
    }).join("");

    matchesGrid.querySelectorAll("[data-join-match]").forEach((btn) => {
      btn.addEventListener("click", () => startApkDownload(btn.getAttribute("data-join-match")));
    });
  }

  // Render Top Earners
  function renderEarners() {
    if (!earnersList) return;
    const list = Array.isArray(cfg.topEarners) ? cfg.topEarners : [];
    earnersList.innerHTML = list.map((p) => {
      const rankClass = p.rank === 1 ? "rank-1" : p.rank === 2 ? "rank-2" : "rank-3";
      return `
        <div class="earner-row">
          <div class="earner-left">
            <span class="rank-circle ${rankClass}">#${Number(p.rank)}</span>
            <div>
              <div class="earner-name">${escapeHtml(p.name)}</div>
              <div class="earner-matches">Total Matches: ${Number(p.matches)}</div>
            </div>
          </div>
          <div class="earner-won">৳${Number(p.won).toLocaleString("en-US")}</div>
        </div>
      `;
    }).join("");
  }

  // Render Payment Methods
  function renderPayments() {
    if (!paymentsRow) return;
    const list = Array.isArray(cfg.paymentMethods) ? cfg.paymentMethods : [];
    paymentsRow.innerHTML = list.map((pm) => {
      const iconHtml = pm.logo
        ? `<img src="${escapeHtml(pm.logo)}" alt="${escapeHtml(pm.name)} logo" />`
        : `<span style="display:inline-block;width:12px;height:12px;border-radius:50%;background:${escapeHtml(pm.color)};"></span>`;
      return `
        <div class="payment-chip" style="border-color:${escapeHtml(pm.color)}66;color:${escapeHtml(pm.color)};box-shadow:0 0 18px ${escapeHtml(pm.color)}22;">
          ${iconHtml}
          <span>${escapeHtml(pm.name)}</span>
        </div>
      `;
    }).join("");
  }

  // APK Download Progress Card & Trigger
  function startApkDownload(fromMatchTitle) {
    if (!downloadCard) return;
    downloadCard.classList.remove("hidden");
    downloadNote.classList.add("hidden");
    downloadCard.scrollIntoView({ behavior: "smooth", block: "center" });

    if (downloadTimer) {
      clearInterval(downloadTimer);
      downloadTimer = null;
    }

    const realUrl = (cfg.apkDownloadUrl || "").trim();
    const fileName = cfg.apkFileName || "Bangla-Master.apk";
    downloadFileLabel.textContent = `File: ${fileName}`;

    if (!realUrl) {
      downloadPercent.textContent = "SETUP";
      downloadProgressFill.style.width = "100%";
      downloadStatus.innerHTML = `Status: <strong>APK Link Needed</strong>`;
      downloadTimeLeft.innerHTML = `Version: <strong>v${escapeHtml(cfg.appVersion || "2.8")}</strong>`;
      downloadNote.textContent = fromMatchTitle
        ? `"${fromMatchTitle}" ম্যাচে জয়েন করতে Bangla Master অ্যাপ ইনস্টল করুন। অ্যাডমিন notice: website/config.js ফাইলে apkDownloadUrl বসালেই আসল APK ডাউনলোড চালু হবে।`
        : `অ্যাডমিন notice: আপনার এক্সপোর্ট করা APK ফাইলটি Firebase Storage বা GitHub Releases-এ আপলোড করে website/config.js ফাইলের apkDownloadUrl ঘরে লিংকটি বসিয়ে দিন।`;
      downloadNote.classList.remove("hidden");
      return;
    }

    let pct = 0;
    const totalSec = 6;
    downloadPercent.textContent = "0%";
    downloadProgressFill.style.width = "0%";
    downloadStatus.innerHTML = `Status: <strong>Downloading...</strong>`;
    downloadTimeLeft.innerHTML = `Time Left: <strong>${totalSec} sec</strong>`;

    // Trigger real browser download immediately
    const link = document.createElement("a");
    link.href = realUrl;
    link.download = fileName;
    link.rel = "noopener";
    document.body.appendChild(link);
    link.click();
    link.remove();

    downloadTimer = setInterval(() => {
      pct = Math.min(100, pct + 10);
      const secLeft = Math.max(0, Math.ceil(((100 - pct) / 100) * totalSec));
      downloadPercent.textContent = `${pct}%`;
      downloadProgressFill.style.width = `${pct}%`;
      downloadTimeLeft.innerHTML = `Time Left: <strong>${secLeft} sec</strong>`;

      if (pct >= 100) {
        clearInterval(downloadTimer);
        downloadTimer = null;
        downloadStatus.innerHTML = `Status: <strong style="color:#4ade80;">Download Started!</strong>`;
        downloadNote.innerHTML = `ডাউনলোড শুরু না হলে <a href="${escapeHtml(realUrl)}" style="color:#00f5ff;font-weight:700;">এখানে ক্লিক করুন</a>।`;
        downloadNote.classList.remove("hidden");
      }
    }, 550);
  }

  function escapeHtml(str) {
    return String(str || "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");
  }

  // Filter click bindings
  document.querySelectorAll(".filter-pill").forEach((pill) => {
    pill.addEventListener("click", () => {
      document.querySelectorAll(".filter-pill").forEach((p) => {
        p.classList.remove("active");
        p.setAttribute("aria-selected", "false");
      });
      pill.classList.add("active");
      pill.setAttribute("aria-selected", "true");
      renderMatches(pill.getAttribute("data-filter") || "ALL");
    });
  });

  // Download CTA buttons
  ["headerDownloadBtn", "heroDownloadBtn"].forEach((id) => {
    const el = document.getElementById(id);
    if (el) el.addEventListener("click", () => startApkDownload(""));
  });

  // RupantorPay redirect handler (banglamaster://payment?transaction_id=...)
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
      fontFamily: "inherit",
    });

    const badge = document.createElement("div");
    badge.textContent = isSuccess ? "✓" : "!";
    Object.assign(badge.style, {
      width: "56px",
      height: "56px",
      margin: "0 auto 12px",
      borderRadius: "50%",
      display: "flex",
      alignItems: "center",
      justifyContent: "center",
      fontSize: "28px",
      fontWeight: "800",
      background: isSuccess ? "#16a34a22" : "#d9770622",
      color: isSuccess ? "#4ade80" : "#fbbf24",
      border: isSuccess ? "2px solid #4ade80" : "2px solid #fbbf24",
    });

    const title = document.createElement("h2");
    title.textContent = isSuccess
      ? "পেমেন্ট সম্পন্ন হয়েছে!"
      : "পেমেন্ট বাতিল হয়েছে";
    Object.assign(title.style, { margin: "0 0 8px", fontSize: "22px" });

    const desc = document.createElement("p");
    desc.textContent = isSuccess
      ? safeTxn
        ? "নিচের বাটনে চাপ দিলে Bangla Master অ্যাপ নিজে থেকেই পেমেন্ট যাচাই করে ওয়ালেটে টাকা যোগ করে দেবে।"
        : "পেমেন্ট সম্পন্ন হয়েছে। অ্যাপে ফিরে গিয়ে Add Money পেজে আপনার Transaction ID দিন।"
      : "কোনো টাকা কাটা হয়নি। আবার চেষ্টা করতে Bangla Master অ্যাপে ফিরে যান।";
    Object.assign(desc.style, {
      margin: "0 0 16px",
      fontSize: "14px",
      lineHeight: "1.6",
      color: "#cbd5e1",
    });

    card.appendChild(badge);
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
      const idLabel = document.createElement("div");
      idLabel.textContent = "Transaction ID";
      Object.assign(idLabel.style, { fontSize: "11px", color: "#94a3b8", marginBottom: "4px" });
      const idVal = document.createElement("div");
      idVal.textContent = safeTxn;
      Object.assign(idVal.style, { fontSize: "16px", fontWeight: "700", color: "#38bdf8" });
      idBox.appendChild(idLabel);
      idBox.appendChild(idVal);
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
        fontSize: "14px",
        fontWeight: "700",
        cursor: "pointer",
      });
      copyBtn.addEventListener("click", () => {
        if (navigator.clipboard && navigator.clipboard.writeText) {
          navigator.clipboard.writeText(safeTxn).then(() => {
            copyBtn.textContent = "কপি হয়েছে ✓";
          }).catch(() => {});
        }
      });
      card.appendChild(copyBtn);
    }

    const deepLink = safeTxn
      ? `banglamaster://payment?transaction_id=${encodeURIComponent(safeTxn)}`
      : "banglamaster://payment";

    const returnBtn = document.createElement("a");
    returnBtn.href = deepLink;
    returnBtn.textContent = isSuccess && safeTxn
      ? "অ্যাপে ফিরে যান (Auto Verify)"
      : "অ্যাপে ফিরে যান";
    Object.assign(returnBtn.style, {
      display: "block",
      width: "100%",
      boxSizing: "border-box",
      padding: "14px 16px",
      borderRadius: "12px",
      background: "linear-gradient(135deg, #22c55e, #0ea5e9)",
      color: "#020617",
      fontSize: "15px",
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
      borderRadius: "10px",
      border: "none",
      background: "transparent",
      color: "#94a3b8",
      fontSize: "13px",
      cursor: "pointer",
    });
    closeBtn.addEventListener("click", () => overlay.remove());
    card.appendChild(closeBtn);

    overlay.appendChild(card);
    document.body.appendChild(overlay);

    // Automatically attempt to return to the app when a valid payment succeeds
    if (isSuccess && safeTxn) {
      setTimeout(() => {
        window.location.href = deepLink;
      }, 900);
    }
  }

  // Interactive Income Calculator
  function setupCalculator() {
    const killsRange = document.getElementById("killsRange");
    const killsCount = document.getElementById("killsCount");
    const rateSelect = document.getElementById("rateSelect");
    const calcAmount = document.getElementById("calcAmount");
    if (!killsRange || !rateSelect || !calcAmount) return;

    function update() {
      const kills = Math.max(0, Number(killsRange.value) || 0);
      const maxKills = Math.max(1, Number(killsRange.max) || 25);
      const rate = Math.max(0, Number(rateSelect.value) || 15);
      killsRange.style.setProperty("--fill", `${Math.round((kills / maxKills) * 100)}%`);
      if (killsCount) killsCount.textContent = `${kills} Kills`;
      calcAmount.textContent = `৳${(kills * rate).toLocaleString("en-US")}`;
    }
    killsRange.addEventListener("input", update);
    rateSelect.addEventListener("change", update);
    update();
  }

  // Initial render
  renderMatches("ALL");
  renderEarners();
  renderPayments();
  setupCalculator();
  handlePaymentReturn();
})();
