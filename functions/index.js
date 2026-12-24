"use strict";

const { onRequest } = require("firebase-functions/v2/https");
const { defineSecret } = require("firebase-functions/params");
const admin = require("firebase-admin");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");

admin.initializeApp();

const DATABASE_ID = "ai-studio-android-banglama-4a038048-7b96-43ff-875c-9dbc8af065f6";
const db = getFirestore(DATABASE_ID);

const RUPANTORPAY_API_KEY = defineSecret("RUPANTORPAY_API_KEY");
const CHECKOUT_URL = "https://payment.rupantorpay.com/api/payment/checkout";
const VERIFY_URL = "https://payment.rupantorpay.com/api/payment/verify-payment";
const CLIENT_HOST = "gen-lang-client-0684432759.web.app";
const REGION = "asia-south1";

/**
 * Verifies the caller's Firebase Auth ID token from Authorization: Bearer <token>.
 */
async function requireAuthUser(req) {
  const header = req.headers.authorization || "";
  if (!header.startsWith("Bearer ")) {
    const err = new Error("লগইন টোকেন পাওয়া যায়নি।");
    err.statusCode = 401;
    throw err;
  }
  const idToken = header.slice(7).trim();
  if (!idToken) {
    const err = new Error("অবৈধ লগইন টোকেন।");
    err.statusCode = 401;
    throw err;
  }
  return admin.auth().verifyIdToken(idToken);
}

/**
 * Calls RupantorPay verify-payment strictly from the server using Secret Manager key.
 */
async function verifyWithRupantorPay(transactionId, apiKey) {
  const resp = await fetch(VERIFY_URL, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "Accept": "application/json",
      "X-API-KEY": apiKey,
    },
    body: JSON.stringify({ transaction_id: transactionId }),
  });

  const rawText = await resp.text();
  let json;
  try {
    json = JSON.parse(rawText);
  } catch {
    const err = new Error(`RupantorPay থেকে সঠিক উত্তর পাওয়া যায়নি (HTTP ${resp.status})`);
    err.statusCode = 502;
    throw err;
  }

  if (!resp.ok) {
    const err = new Error(json.message || `যাচাই ব্যর্থ (HTTP ${resp.status})`);
    err.statusCode = 400;
    throw err;
  }

  const status = String(json.status || "").trim().toUpperCase();
  const amountBdt = Math.floor(Number(json.amount || 0));
  const verifiedTxnId = String(json.transaction_id || transactionId).trim();
  const trxId = String(json.trx_id || verifiedTxnId).trim();
  const paymentMethod = String(json.payment_method || "RupantorPay").trim().slice(0, 30);
  const metaData = json.meta_data || json.metadata || {};

  if (status !== "COMPLETED") {
    const err = new Error(
      status === "PENDING"
        ? "পেমেন্টটি এখনো পেন্ডিং অবস্থায় আছে। কয়েক সেকেন্ড পর আবার চেষ্টা করুন।"
        : `পেমেন্টটি সম্পন্ন হয়নি (স্ট্যাটাস: ${status || "UNKNOWN"})।`
    );
    err.statusCode = 400;
    throw err;
  }

  if (!Number.isFinite(amountBdt) || amountBdt < 10 || amountBdt > 50000) {
    const err = new Error(`অবৈধ টাকার পরিমাণ পাওয়া গেছে: ৳${amountBdt}`);
    err.statusCode = 400;
    throw err;
  }

  return {
    transactionId: verifiedTxnId,
    trxId,
    amountBdt,
    paymentMethod,
    metaData,
  };
}

/**
 * Atomically claims a verified transaction ID globally across all users
 * and credits depositBalance + walletBalance in Firestore.
 */
async function creditVerifiedDeposit({ uid, verified, invoiceId = "" }) {
  const safeTxn = verified.transactionId.replace(/[^A-Za-z0-9_-]/g, "_").slice(0, 50);
  if (!safeTxn) {
    const err = new Error("অবৈধ Transaction ID।");
    err.statusCode = 400;
    throw err;
  }

  const claimRef = db.collection("rupantorpayClaims").doc(safeTxn);
  const userRef = db.collection("users").doc(uid);
  const txRef = userRef.collection("transactions").doc(`rp_${safeTxn}`);
  const notifRef = userRef.collection("notifications").doc();

  await db.runTransaction(async (txn) => {
    const claimSnap = await txn.get(claimRef);
    if (claimSnap.exists) {
      const err = new Error(`এই পেমেন্টটি (${safeTxn}) আগেই ভেরিফাই করে ওয়ালেটে যোগ করা হয়েছে!`);
      err.statusCode = 409;
      throw err;
    }

    const userSnap = await txn.get(userRef);
    if (!userSnap.exists) {
      const err = new Error("ইউজার প্রোফাইল পাওয়া যায়নি।");
      err.statusCode = 404;
      throw err;
    }

    const curDeposit = Number(userSnap.get("depositBalance") || 0);
    const curWinning = Number(userSnap.get("winningBalance") || 0);
    const newDeposit = Math.min(curDeposit + verified.amountBdt, 1000000);
    const newWallet = Math.min(newDeposit + curWinning, 1000000);

    txn.set(claimRef, {
      userId: uid,
      transactionId: verified.transactionId,
      trxId: verified.trxId,
      amountBdt: verified.amountBdt,
      paymentMethod: verified.paymentMethod,
      invoiceId: String(invoiceId || "").slice(0, 60),
      claimedAt: FieldValue.serverTimestamp(),
    });

    txn.set(txRef, {
      userId: uid,
      type: "DEPOSIT",
      amount: verified.amountBdt,
      method: verified.paymentMethod,
      accountNumber: "RupantorPay",
      trxId: verified.trxId.slice(0, 50),
      invoiceId: String(invoiceId || "").slice(0, 60),
      verifyMode: "AUTO",
      status: "COMPLETED",
      note: `RupantorPay Verified (${verified.paymentMethod} • ${safeTxn})`.slice(0, 180),
      createdAt: FieldValue.serverTimestamp(),
      updatedAt: FieldValue.serverTimestamp(),
    });

    txn.update(userRef, {
      depositBalance: newDeposit,
      walletBalance: newWallet,
      updatedAt: FieldValue.serverTimestamp(),
    });

    txn.set(notifRef, {
      userId: uid,
      title: "অটো ডিপোজিট সফল! (RupantorPay)",
      body: `৳${verified.amountBdt} (${verified.paymentMethod} • ID: ${safeTxn}) আপনার ওয়ালেটে যোগ হয়েছে।`,
      category: "WALLET",
      unread: true,
      createdAt: FieldValue.serverTimestamp(),
      updatedAt: FieldValue.serverTimestamp(),
    });
  });

  return safeTxn;
}

function setCors(res) {
  res.set("Access-Control-Allow-Origin", "*");
  res.set("Access-Control-Allow-Headers", "Content-Type, Authorization");
  res.set("Access-Control-Allow-Methods", "POST, OPTIONS");
}

/**
 * 1) POST /rupantorpayCheckout
 * Authenticated endpoint creating a RupantorPay hosted checkout session.
 */
exports.rupantorpayCheckout = onRequest(
  { region: REGION, secrets: [RUPANTORPAY_API_KEY], maxInstances: 10 },
  async (req, res) => {
    setCors(res);
    if (req.method === "OPTIONS") return res.status(204).send("");
    if (req.method !== "POST") return res.status(405).json({ error: "Method not allowed" });

    try {
      const decoded = await requireAuthUser(req);
      const amountBdt = Math.floor(Number(req.body?.amountBdt || 0));
      const fullname = String(req.body?.fullname || decoded.name || "Bangla Master Player").trim().slice(0, 60);
      const email = String(req.body?.email || decoded.email || "player@banglamaster.app").trim().slice(0, 120);
      const invoiceId = String(req.body?.invoiceId || `INV${Date.now()}`).trim().slice(0, 60);

      if (!Number.isFinite(amountBdt) || amountBdt < 10 || amountBdt > 5000) {
        return res.status(400).json({ error: "টাকার পরিমাণ অবশ্যই ৳১০ থেকে ৳৫,০০০-এর মধ্যে হতে হবে।" });
      }

      const webhookUrl = `https://${REGION}-${process.env.GCLOUD_PROJECT}.cloudfunctions.net/rupantorpayWebhook`;
      const apiKey = RUPANTORPAY_API_KEY.value();

      const resp = await fetch(CHECKOUT_URL, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "Accept": "application/json",
          "X-API-KEY": apiKey,
          "X-CLIENT": CLIENT_HOST,
        },
        body: JSON.stringify({
          fullname,
          email,
          amount: String(amountBdt),
          success_url: `https://${CLIENT_HOST}/?payment=success`,
          cancel_url: `https://${CLIENT_HOST}/?payment=cancel`,
          webhook_url: webhookUrl,
          meta_data: {
            userId: decoded.uid,
            invoiceId,
            type: "DEPOSIT",
          },
        }),
      });

      const raw = await resp.text();
      let json = {};
      try {
        json = JSON.parse(raw);
      } catch {
        return res.status(502).json({ error: `গেটওয়ে থেকে সঠিক উত্তর পাওয়া যায়নি (HTTP ${resp.status})` });
      }

      const paymentUrl = String(json.payment_url || "").trim();
      if (!resp.ok || !paymentUrl.startsWith("https://")) {
        return res.status(400).json({ error: json.message || "RupantorPay চেকআউট তৈরি হয়নি।" });
      }

      await db.collection("rupantorpaySessions").doc(invoiceId).set({
        userId: decoded.uid,
        amountBdt,
        status: "CREATED",
        createdAt: FieldValue.serverTimestamp(),
      });

      return res.status(200).json({ paymentUrl, invoiceId });
    } catch (err) {
      const code = err.statusCode || 500;
      return res.status(code).json({ error: err.message || "সার্ভার ত্রুটি হয়েছে।" });
    }
  }
);

/**
 * 2) POST /rupantorpayVerify
 * Authenticated endpoint that verifies transaction_id with RupantorPay server-side
 * and atomically credits the authenticated user's wallet.
 */
exports.rupantorpayVerify = onRequest(
  { region: REGION, secrets: [RUPANTORPAY_API_KEY], maxInstances: 10 },
  async (req, res) => {
    setCors(res);
    if (req.method === "OPTIONS") return res.status(204).send("");
    if (req.method !== "POST") return res.status(405).json({ error: "Method not allowed" });

    try {
      const decoded = await requireAuthUser(req);
      const transactionId = String(req.body?.transactionId || "").trim();
      const invoiceId = String(req.body?.invoiceId || "").trim().slice(0, 60);

      if (!/^[A-Za-z0-9_-]{4,64}$/.test(transactionId)) {
        return res.status(400).json({ error: "সঠিক RupantorPay Transaction ID লিখুন।" });
      }

      const verified = await verifyWithRupantorPay(transactionId, RUPANTORPAY_API_KEY.value());
      const safeTxn = await creditVerifiedDeposit({ uid: decoded.uid, verified, invoiceId });

      return res.status(200).json({
        ok: true,
        transactionId: safeTxn,
        trxId: verified.trxId,
        amountBdt: verified.amountBdt,
        paymentMethod: verified.paymentMethod,
      });
    } catch (err) {
      const code = err.statusCode || 500;
      return res.status(code).json({ error: err.message || "পেমেন্ট যাচাই ব্যর্থ হয়েছে।" });
    }
  }
);

/**
 * 3) POST /rupantorpayWebhook
 * Server-to-server webhook callback from RupantorPay. Always re-verifies
 * transaction_id with RupantorPay API before crediting any balance.
 */
exports.rupantorpayWebhook = onRequest(
  { region: REGION, secrets: [RUPANTORPAY_API_KEY], maxInstances: 10 },
  async (req, res) => {
    if (req.method !== "POST") return res.status(405).send("Method Not Allowed");

    try {
      const transactionId = String(
        req.body?.transaction_id || req.body?.transactionId || req.query?.transaction_id || ""
      ).trim();
      if (!/^[A-Za-z0-9_-]{4,64}$/.test(transactionId)) {
        return res.status(400).json({ ok: false, error: "Invalid transaction_id" });
      }

      const verified = await verifyWithRupantorPay(transactionId, RUPANTORPAY_API_KEY.value());
      const meta = verified.metaData || {};
      const uid = String(meta.userId || "").trim();
      const invoiceId = String(meta.invoiceId || "").trim();

      if (!uid) {
        return res.status(200).json({ ok: true, note: "No userId in metadata" });
      }

      try {
        await creditVerifiedDeposit({ uid, verified, invoiceId });
      } catch (err) {
        if (err.statusCode === 409) {
          return res.status(200).json({ ok: true, alreadyCredited: true });
        }
        throw err;
      }

      return res.status(200).json({ ok: true, credited: true, amountBdt: verified.amountBdt });
    } catch (err) {
      console.error("Webhook error:", err);
      return res.status(500).json({ ok: false, error: err.message || "Webhook failed" });
    }
  }
);
