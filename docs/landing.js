(() => {
  const cfg = window.BANGLA_MASTER_CONFIG || {};
  const apkUrl = cfg.apkDownloadUrl || "https://github.com/mahi3754747-hue/Bangla-Master/releases/latest/download/Bangla-Master.apk";

  // Match preview list (synced with Bangla Master web app)
  const sampleMatches = [
    {
      title: "FF CS MATCH #101",
      type: "Solo",
      time: "Today, 08:00 PM",
      prize: 500,
      perKill: 15,
      entry: 30,
      filled: 38,
      total: 48
    },
    {
      title: "BERMUDA SQUAD #202",
      type: "Squad",
      time: "Today, 09:30 PM",
      prize: 1200,
      perKill: 25,
      entry: 100,
      filled: 42,
      total: 48
    },
    {
      title: "CLASH SQUAD DUO #304",
      type: "Duo",
      time: "Tonight, 10:15 PM",
      prize: 800,
      perKill: 20,
      entry: 50,
      filled: 26,
      total: 32
    },
    {
      title: "BOOYAH NIGHT SOLO #405",
      type: "Solo",
      time: "Tonight, 11:00 PM",
      prize: 650,
      perKill: 15,
      entry: 25,
      filled: 31,
      total: 48
    }
  ];

  const matchesGrid = document.getElementById("matchesGrid");
  const filterBtns = document.querySelectorAll(".filter-pills .pill");

  function renderMatches(filter = "ALL") {
    if (!matchesGrid) return;
    const rows = filter === "ALL"
      ? sampleMatches
      : sampleMatches.filter((m) => m.type.toLowerCase() === filter.toLowerCase());

    matchesGrid.innerHTML = rows.map((m) => {
      const left = Math.max(0, m.total - m.filled);
      const pct = Math.min(100, Math.round((m.filled / m.total) * 100));
      return `
        <article class="match-card">
          <div class="match-top">
            <h3 class="match-title">${m.title}</h3>
            <span class="match-tag">${m.type.toUpperCase()} MATCH</span>
          </div>
          <p class="match-time">🕒 ${m.time}</p>
          <div class="match-stats">
            <div><span class="stat-label">PRIZE POOL</span><strong class="stat-val stat-green">৳${m.prize}</strong></div>
            <div><span class="stat-label">PER KILL</span><strong class="stat-val stat-cyan">৳${m.perKill}</strong></div>
            <div><span class="stat-label">ENTRY</span><strong class="stat-val">৳${m.entry}</strong></div>
          </div>
          <div class="slot-meta">
            <span>Slots: ${m.filled}/${m.total}</span>
            <span class="slot-left">${left} Left!</span>
          </div>
          <div class="slot-track"><div class="slot-fill" style="width:${pct}%"></div></div>
          <a href="./app.html#matches" class="join-btn">JOIN MATCH (WEB)</a>
        </article>
      `;
    }).join("");
  }

  filterBtns.forEach((btn) => {
    btn.addEventListener("click", () => {
      filterBtns.forEach((b) => b.classList.remove("active"));
      btn.classList.add("active");
      renderMatches(btn.dataset.filter || "ALL");
    });
  });
  renderMatches("ALL");

  // Interactive Income Calculator
  const killsRange = document.getElementById("killsRange");
  const killsCount = document.getElementById("killsCount");
  const rateSelect = document.getElementById("rateSelect");
  const calcAmount = document.getElementById("calcAmount");

  function updateCalc() {
    const kills = Number(killsRange?.value || 0);
    const rate = Number(rateSelect?.value || 15);
    if (killsCount) killsCount.textContent = `${kills} Kills`;
    if (calcAmount) calcAmount.textContent = `৳${kills * rate}`;
  }
  killsRange?.addEventListener("input", updateCalc);
  rateSelect?.addEventListener("change", updateCalc);
  updateCalc();

  // Animated APK Download Progress Card + Direct Trigger
  const dlCard = document.getElementById("downloadProgressCard");
  const dlPercent = document.getElementById("dlPercent");
  const dlFill = document.getElementById("dlFill");
  const dlStatus = document.getElementById("dlStatus");
  const dlFallback = document.getElementById("dlFallbackLink");
  if (dlFallback) dlFallback.href = apkUrl;

  let timer = null;
  function startApkDownload() {
    if (!dlCard) {
      window.location.href = apkUrl;
      return;
    }
    dlCard.classList.remove("hidden");
    dlCard.scrollIntoView({ behavior: "smooth", block: "center" });
    if (timer) clearInterval(timer);

    let pct = 5;
    if (dlFill) dlFill.style.width = `${pct}%`;
    if (dlPercent) dlPercent.textContent = `${pct}%`;
    if (dlStatus) dlStatus.textContent = "Starting download...";

    // Trigger real APK download immediately via hidden anchor
    const a = document.createElement("a");
    a.href = apkUrl;
    a.download = cfg.apkFileName || "Bangla-Master.apk";
    a.rel = "noopener";
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);

    timer = setInterval(() => {
      pct = Math.min(100, pct + Math.floor(Math.random() * 14 + 9));
      if (dlFill) dlFill.style.width = `${pct}%`;
      if (dlPercent) dlPercent.textContent = `${pct}%`;
      if (dlStatus) {
        dlStatus.textContent = pct >= 100
          ? "Download started! Check browser notifications."
          : "Downloading Bangla-Master.apk...";
      }
      if (pct >= 100) {
        clearInterval(timer);
        timer = null;
      }
    }, 240);
  }

  document.querySelectorAll(".js-download-apk").forEach((el) => {
    el.addEventListener("click", startApkDownload);
  });
})();
