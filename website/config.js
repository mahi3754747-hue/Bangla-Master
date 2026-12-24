/**
 * Bangla Master Official Website Configuration
 * শুধু নিচের তথ্যগুলো আপনার নিজের লিংক দিয়ে বদলে নিন।
 */
window.BM_SITE_CONFIG = {
  appName: "BANGLA MASTER",
  appSubtitle: "Next-Gen Esports Platform",
  appVersion: "2.4",
  apkFileName: "BanglaMaster_2.4.apk",

  // আপনার এক্সপোর্ট করা APK ফাইলটি Firebase Storage বা GitHub Releases-এ আপলোড করে
  // সরাসরি ডাউনলোড লিংকটি নিচে "" এর ভেতরে বসিয়ে দিন:
  // উদাহরণ: "https://firebasestorage.googleapis.com/v0/b/gen-lang-client-0684432759.firebasestorage.app/o/BanglaMaster_2.4.apk?alt=media"
  apkDownloadUrl: "",

  apkSizeLabel: "24 MB",
  telegramUrl: "https://t.me/", // আপনার অফিসিয়াল Telegram চ্যানেল/গ্রুপের লিংক বসান
  supportEmail: "mahi3754747@gmail.com",
  siteUrl: "https://gen-lang-client-0684432759.web.app",

  marqueeItems: [
    "স্বাগতম BANGLA MASTER এ!",
    "প্রতিদিন ৫০+ কাস্টম রুম ম্যাচ",
    "সরাসরি বিকাশ/নগদ/রকেট/উপায় ১ ঘণ্টার মধ্যে টাকা তুলে নিন!",
    "যেকোনো প্রয়োজনে সাপোর্ট টিমে যোগাযোগ করুন",
    "v2.4 লাইভ • Play Protect সেফ বিল্ড"
  ],

  paymentMethods: [
    { name: "bKash", color: "#E2136E", logo: "assets/bkash.png" },
    { name: "Nagad", color: "#F7941D", logo: "assets/nagad.png" },
    { name: "Rocket", color: "#8C3494", logo: "assets/rocket.png" },
    { name: "Upay", color: "#00B5E2", logo: "" }
  ],

  // ওয়েবসাইটে দেখানোর জন্য টুর্নামেন্ট তালিকা (ইচ্ছামতো এডিট করতে পারবেন)
  matches: [
    {
      id: "m101",
      title: "FF CS MATCH #101",
      mode: "SOLO",
      badge: "SOLO MATCH",
      schedule: "Today, 08:00 PM",
      prizePool: 500,
      perKill: 15,
      entryFee: 30,
      filledSlots: 38,
      totalSlots: 48
    },
    {
      id: "m202",
      title: "BERMUDA SQUAD #202",
      mode: "SQUAD",
      badge: "SQUAD MATCH",
      schedule: "Today, 09:30 PM",
      prizePool: 1200,
      perKill: 25,
      entryFee: 100,
      filledSlots: 42,
      totalSlots: 48
    },
    {
      id: "m303",
      title: "CLASH DUO RUSH #303",
      mode: "DUO",
      badge: "DUO MATCH",
      schedule: "Today, 10:15 PM",
      prizePool: 800,
      perKill: 20,
      entryFee: 60,
      filledSlots: 28,
      totalSlots: 48
    },
    {
      id: "m404",
      title: "BR FULL MAP SOLO #404",
      mode: "SOLO",
      badge: "SOLO MATCH",
      schedule: "Today, 11:00 PM",
      prizePool: 1000,
      perKill: 20,
      entryFee: 40,
      filledSlots: 31,
      totalSlots: 48
    }
  ],

  // ওয়েবসাইটে দেখানোর জন্য Top Earners তালিকা (ইচ্ছামতো এডিট করতে পারবেন)
  topEarners: [
    { rank: 1, name: "DARK_KILLER_FF", matches: 142, won: 8450 },
    { rank: 2, name: "VIPER_PRO_BD", matches: 110, won: 6120 },
    { rank: 3, name: "NOOB_HEADSHOT", matches: 89, won: 4900 }
  ]
};
