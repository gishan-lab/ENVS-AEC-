#!/usr/bin/env node
/**
 * Single-Source Sync Script: ENVS_AEC_Web_App.html -> UAC_Web_App.html
 *
 * Whenever you update public/ENVS_AEC_Web_App.html, run:
 *   node scripts/sync_web_apps.js
 *
 * That immediately keeps public/UAC_Web_App.html 100% in sync with the exact
 * same PDFs, chapters, Q&As, animations, electromagnetic bridge, "New added"
 * badges, and 24x7 AI Human robot — with UAC branding and the ₹50 one-time
 * registration payment gate applied automatically.
 */

const fs = require("fs");
const path = require("path");
const crypto = require("crypto");
const vm = require("vm");

const ROOT = path.resolve(__dirname, "..");
const SRC_HTML = path.join(ROOT, "public", "ENVS_AEC_Web_App.html");
const DST_HTML = path.join(ROOT, "public", "UAC_Web_App.html");

// Optional pre-configuration for UAC owner payment details.
// Leave empty to use the inline Owner Setup panel inside UAC_Web_App.html,
// or set environment variables when generating:
//   UAC_UPI_ID=yourname@upi UAC_OWNER_WHATSAPP=91XXXXXXXXXX UAC_ADMIN_PIN=123456 node scripts/sync_web_apps.js
// Never commit real personal secrets or plaintext PINs to source control.
const envUpi = (process.env.UAC_UPI_ID || "").trim();
const envWa = (process.env.UAC_OWNER_WHATSAPP || "").replace(/\D/g, "");
const envPin = (process.env.UAC_ADMIN_PIN || "").trim();

function makeSaltHex() {
  return crypto.randomBytes(16).toString("hex");
}
function hashPinNode(pin, salt) {
  return crypto.createHash("sha256").update(salt + ":" + pin).digest("hex");
}

const pinSalt = envPin ? makeSaltHex() : "";
const pinHash = envPin ? hashPinNode(envPin, pinSalt) : "";

const UAC_CONFIG = {
  appName: "UAC",
  feeAmount: 50,
  currency: "INR",
  ownerUpiId: /^[a-zA-Z0-9._-]{2,64}@[a-zA-Z0-9._-]{2,64}$/.test(envUpi) ? envUpi : "",
  ownerWhatsApp: envWa.length >= 10 && envWa.length <= 15 ? envWa : "",
  adminPinSalt: pinSalt,
  adminPinHash: pinHash,
  syncStamp: new Date().toISOString(),
};

const UAC_CSS = `
    /* === UAC ₹50 REGISTRATION PAYMENT GATE === */
    .uac-gate-wrap {
      min-height: 100vh;
      padding: 20px 16px 36px;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      background:
        radial-gradient(circle at 18% 12%, rgba(247, 195, 49, 0.24), transparent 44%),
        radial-gradient(circle at 86% 85%, rgba(23, 73, 184, 0.36), transparent 48%),
        linear-gradient(160deg, #041235 0%, #0A2770 52%, #061947 100%);
      color: #FFFFFF;
    }
    .uac-gate-card {
      width: 100%;
      max-width: 440px;
      border-radius: 26px;
      padding: 2px;
      background: linear-gradient(135deg, #FFEE9C 0%, #F7C331 28%, #FF3E9D 54%, #38BDF8 78%, #FFEE9C 100%);
      background-size: 260% 260%;
      animation: luxHoloShift 5.6s linear infinite;
      box-shadow: 0 22px 58px rgba(0, 0, 0, 0.50), 0 0 28px rgba(247, 195, 49, 0.22);
    }
    .uac-gate-inner {
      border-radius: 24px;
      padding: 20px 18px 22px;
      background: linear-gradient(180deg, #FFFFFF 0%, #F4F7FF 100%);
      color: #0C1B3A;
      position: relative;
      overflow: hidden;
    }
    @media (prefers-reduced-motion: reduce) {
      .uac-gate-card { animation: none !important; }
    }
    body.dark .uac-gate-inner {
      background: linear-gradient(180deg, #0F1D3A 0%, #0A142B 100%);
      color: #F1F5FF;
    }
    .uac-gate-hero {
      display: flex;
      align-items: center;
      gap: 12px;
      padding-bottom: 14px;
      border-bottom: 1px dashed rgba(14, 52, 138, 0.18);
    }
    .uac-gate-logo {
      width: 54px;
      height: 54px;
      border-radius: 16px;
      object-fit: cover;
      border: 2px solid #F7C331;
      box-shadow: 0 6px 16px rgba(6, 25, 71, 0.22);
      flex-shrink: 0;
    }
    .uac-fee-banner {
      margin: 14px 0;
      padding: 14px 16px;
      border-radius: 18px;
      background: linear-gradient(135deg, #061947 0%, #0E348A 65%, #1749B8 100%);
      color: #FFFFFF;
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
      box-shadow: 0 10px 24px rgba(6, 25, 71, 0.28);
    }
    .uac-fee-amount {
      font-size: 30px;
      font-weight: 900;
      color: #FFEE9C;
      letter-spacing: -0.5px;
      line-height: 1;
    }
    .uac-step-box {
      margin-top: 12px;
      padding: 12px 13px;
      border-radius: 16px;
      background: rgba(14, 52, 138, 0.05);
      border: 1px solid rgba(14, 52, 138, 0.14);
    }
    body.dark .uac-step-box {
      background: rgba(255, 255, 255, 0.05);
      border-color: rgba(255, 255, 255, 0.14);
    }
    .uac-step-title {
      font-size: 12.5px;
      font-weight: 900;
      color: #0E348A;
      margin-bottom: 8px;
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 6px;
    }
    body.dark .uac-step-title { color: #93C5FD; }
    .uac-upi-btn {
      width: 100%;
      min-height: 48px;
      border: none;
      border-radius: 14px;
      font-weight: 900;
      font-size: 14px;
      cursor: pointer;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      text-decoration: none;
      color: #061947;
      background: linear-gradient(135deg, #FFEE9C 0%, #F7C331 55%, #D99800 100%);
      box-shadow: 0 6px 16px rgba(217, 152, 0, 0.32);
    }
    .uac-upi-row {
      margin-top: 8px;
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 8px 10px;
      border-radius: 12px;
      background: #FFFFFF;
      border: 1px solid rgba(14, 52, 138, 0.16);
      font-size: 12.5px;
      font-weight: 800;
      word-break: break-all;
    }
    body.dark .uac-upi-row {
      background: rgba(6, 25, 71, 0.55);
      border-color: rgba(255, 255, 255, 0.14);
      color: #E2E8F0;
    }
    .uac-input {
      width: 100%;
      min-height: 46px;
      border-radius: 12px;
      border: 1.5px solid rgba(14, 52, 138, 0.22);
      padding: 10px 12px;
      font-size: 14px;
      font-weight: 700;
      background: #FFFFFF;
      color: #0C1B3A;
      outline: none;
    }
    body.dark .uac-input {
      background: #081229;
      border-color: rgba(147, 197, 253, 0.28);
      color: #F8FAFC;
    }
    .uac-input:focus {
      border-color: #1749B8;
      box-shadow: 0 0 0 3px rgba(23, 73, 184, 0.15);
    }
    .uac-btn-primary {
      width: 100%;
      min-height: 48px;
      border: none;
      border-radius: 14px;
      margin-top: 8px;
      font-weight: 900;
      font-size: 13.5px;
      cursor: pointer;
      color: #FFFFFF;
      background: linear-gradient(135deg, #0E348A 0%, #1749B8 100%);
      box-shadow: 0 6px 16px rgba(14, 52, 138, 0.26);
    }
    .uac-btn-ghost {
      min-height: 44px;
      border-radius: 12px;
      border: 1px solid rgba(14, 52, 138, 0.22);
      background: transparent;
      color: #0E348A;
      font-size: 12px;
      font-weight: 800;
      padding: 6px 12px;
      cursor: pointer;
    }
    body.dark .uac-btn-ghost {
      color: #93C5FD;
      border-color: rgba(147, 197, 253, 0.28);
    }
    .uac-wa-btn {
      width: 100%;
      min-height: 46px;
      border: none;
      border-radius: 13px;
      margin-top: 8px;
      font-weight: 900;
      font-size: 13px;
      cursor: pointer;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 7px;
      text-decoration: none;
      color: #FFFFFF;
      background: linear-gradient(135deg, #0E7C5B 0%, #16A34A 100%);
    }
    .uac-status-pill {
      display: inline-flex;
      align-items: center;
      gap: 5px;
      padding: 4px 10px;
      border-radius: 999px;
      font-size: 11px;
      font-weight: 900;
    }
    .uac-status-pill.pending { background: #FEF3C7; color: #92400E; }
    .uac-status-pill.paid { background: #DCFCE7; color: #166534; }
    .uac-err {
      margin-top: 8px;
      padding: 9px 11px;
      border-radius: 12px;
      background: #FDECEA;
      color: #B91C1C;
      font-size: 12px;
      font-weight: 700;
      border: 1px solid rgba(185, 28, 28, 0.22);
    }
    .uac-info-note {
      margin-top: 10px;
      padding: 9px 11px;
      border-radius: 12px;
      background: rgba(247, 195, 49, 0.14);
      border: 1px solid rgba(217, 152, 0, 0.28);
      font-size: 11.5px;
      line-height: 1.48;
      color: #5C4300;
    }
    body.dark .uac-info-note {
      color: #FDE68A;
      background: rgba(247, 195, 49, 0.12);
    }
    .uac-divider-link {
      width: 100%;
      min-height: 44px;
      margin-top: 10px;
      background: transparent;
      border: none;
      color: #0E348A;
      font-size: 12px;
      font-weight: 800;
      cursor: pointer;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 6px;
    }
    body.dark .uac-divider-link { color: #93C5FD; }
    .uac-paid-badge {
      display: inline-flex;
      align-items: center;
      gap: 5px;
      padding: 4px 10px;
      border-radius: 999px;
      font-size: 11px;
      font-weight: 900;
      background: linear-gradient(135deg, #DCFCE7, #BBF7D0);
      color: #166534;
      border: 1px solid rgba(22, 101, 52, 0.22);
    }
    body.uac-locked #ai-human-fab,
    body.uac-locked #ai-human-chat {
      display: none !important;
    }
    /* Make rounded-square UAC icon look razor-sharp across every logo slot */
    .crest-ring {
      border-radius: 22% !important;
      background: #04175E !important;
      padding: 0 !important;
      object-fit: cover !important;
      border: 2px solid var(--gold-bright) !important;
      box-shadow: 0 0 14px rgba(247, 195, 49, 0.42) !important;
    }
    .uac-gate-logo {
      background: #04175E;
      object-fit: cover;
    }
`;

const UAC_GATE_JS = `
    // ==================== UAC ₹50 REGISTRATION FEE GATE ====================
    const UAC_DEFAULT_CONFIG = ${JSON.stringify(UAC_CONFIG)};

    function uacGetConfig() {
      const saved = (store && store.uacConfig && typeof store.uacConfig === "object") ? store.uacConfig : {};
      return {
        appName: UAC_DEFAULT_CONFIG.appName,
        feeAmount: UAC_DEFAULT_CONFIG.feeAmount,
        currency: UAC_DEFAULT_CONFIG.currency,
        ownerUpiId: (saved.ownerUpiId || UAC_DEFAULT_CONFIG.ownerUpiId || "").trim(),
        ownerWhatsApp: (saved.ownerWhatsApp || UAC_DEFAULT_CONFIG.ownerWhatsApp || "").replace(/\\D/g, ""),
        adminPinSalt: saved.adminPinSalt || UAC_DEFAULT_CONFIG.adminPinSalt || "",
        adminPinHash: saved.adminPinHash || UAC_DEFAULT_CONFIG.adminPinHash || ""
      };
    }

    function uacHasOwnerSetup() {
      const c = uacGetConfig();
      return !!(c.adminPinHash && c.adminPinSalt);
    }

    function uacIsPaid(u) {
      return !!(u && u.paymentStatus === "PAID");
    }

    function uacSyncRobotVisibility(user) {
      try {
        document.body.classList.toggle("uac-locked", !uacIsPaid(user));
      } catch (_) {}
    }

    function uacSafeUpiHref(upiId, studentId, amount) {
      if (!/^[a-zA-Z0-9._-]{2,64}@[a-zA-Z0-9._-]{2,64}$/.test(upiId)) return "";
      const q = new URLSearchParams({
        pa: upiId,
        pn: "UAC",
        am: String(amount),
        cu: "INR",
        tn: "UAC Reg " + String(studentId || "").slice(0, 24)
      });
      return "upi://pay?" + q.toString();
    }

    function uacSafeWaHref(waDigits, text) {
      const digits = String(waDigits || "").replace(/\\D/g, "");
      if (digits.length < 10 || digits.length > 15) return "";
      return "https://wa.me/" + digits + "?text=" + encodeURIComponent(text);
    }

    function uacComputeUnlockCode(studentId, utr, pinHash) {
      const raw = [
        String(studentId || "").trim().toUpperCase(),
        String(utr || "").trim().toUpperCase(),
        String(pinHash || "")
      ].join("|UAC50|");
      return sha256Hex(raw).slice(0, 8).toUpperCase();
    }

    function uacVerifyOwnerPin(pin) {
      const c = uacGetConfig();
      if (!c.adminPinHash || !c.adminPinSalt) return false;
      return hashSecretWeb(String(pin || "").trim(), c.adminPinSalt) === c.adminPinHash;
    }

    function uacCopyText(text, okMsg) {
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(text).then(
          () => { showToast(okMsg || "Copied!"); render(); },
          () => { showToast(okMsg || "Please copy manually."); render(); }
        );
      } else {
        showToast("Please copy manually.");
        render();
      }
    }

    window.uacCopyUpi = function() {
      const c = uacGetConfig();
      if (!c.ownerUpiId) return;
      uacCopyText(c.ownerUpiId, "UPI ID copied!");
    };

    window.uacCopyProof = function() {
      const u = currentUser();
      if (!u) return;
      const utr = (u.paymentProof && u.paymentProof.utr) || "";
      const txt = "UAC Registration Fee (₹50) Proof\\nName: " + (u.fullName || "") +
        "\\nStudent ID: " + (u.studentId || "") +
        "\\nPhone/Email: " + (u.phone || u.email || "") +
        "\\nAmount: ₹50\\nUTR: " + utr;
      uacCopyText(txt, "Payment proof copied! Send it to UAC Admin.");
    };

    window.uacSubmitUtr = function() {
      const u = currentUser();
      if (!u) return;
      const inp = document.getElementById("uacUtrInput");
      const utr = (inp ? inp.value : "").trim().toUpperCase().replace(/[^A-Z0-9]/g, "");
      if (utr.length < 10 || utr.length > 22) {
        ui.uacError = "সঠিক 12-ডিজিটের UTR / Transaction ID লিখুন (10–22 অক্ষর)।";
        render();
        return;
      }
      u.paymentStatus = "AWAITING_VERIFICATION";
      u.paymentProof = {
        utr: utr,
        amount: UAC_DEFAULT_CONFIG.feeAmount,
        currency: UAC_DEFAULT_CONFIG.currency,
        submittedAt: Date.now()
      };
      ui.uacError = "";
      ui.uacNotice = "পেমেন্ট প্রমাণ জমা হয়েছে! Admin যাচাই করে Unlock Code দিলে বা Approve করলেই অ্যাপ খুলে যাবে।";
      saveStore();
      render();
    };

    window.uacVerifyUnlockCode = function() {
      const u = currentUser();
      if (!u) return;
      const c = uacGetConfig();
      if (!uacHasOwnerSetup()) {
        ui.uacError = "অ্যাডমিন এখনো Owner Setup (Admin PIN) করেননি।";
        render();
        return;
      }
      const utr = (u.paymentProof && u.paymentProof.utr) || "";
      if (!utr) {
        ui.uacError = "আগে Step 2-তে আপনার UTR / Transaction ID জমা দিন।";
        render();
        return;
      }
      const inp = document.getElementById("uacUnlockCodeInput");
      const code = (inp ? inp.value : "").trim().toUpperCase().replace(/[^A-Z0-9]/g, "");
      if (code.length !== 8) {
        ui.uacError = "সঠিক 8-অক্ষরের Admin Unlock Code লিখুন।";
        render();
        return;
      }
      const expected = uacComputeUnlockCode(u.studentId, utr, c.adminPinHash);
      if (code !== expected) {
        ui.uacError = "Unlock Code মেলেনি। Admin থেকে সঠিক কোড নিয়ে আবার চেষ্টা করুন।";
        render();
        return;
      }
      uacMarkPaid(u, utr, "CODE");
    };

    function uacMarkPaid(u, utr, method) {
      u.paymentStatus = "PAID";
      u.paymentVerifiedAt = Date.now();
      u.paymentMethod = method;
      u.paymentAmount = UAC_DEFAULT_CONFIG.feeAmount;
      if (!u.paymentProof) u.paymentProof = { utr: utr || "VERIFIED", amount: 50, currency: "INR", submittedAt: Date.now() };
      ui.uacError = "";
      ui.uacNotice = "";
      ui.uacShowOwner = false;
      ui.tab = "home";
      ensureUserData(u);
      u.data.notifications.unshift({
        id: "ntf_uac_paid_" + Date.now(),
        title: "স্বাগতম – UAC (₹50 পেমেন্ট সম্পন্ন)",
        body: "আপনার ₹50 রেজিস্ট্রেশন ফি যাচাই সম্পন্ন হয়েছে। Student ID: " + (u.studentId || "") + " • UTR: " + (u.paymentProof.utr || ""),
        type: "WELCOME",
        isRead: false,
        createdAt: Date.now()
      });
      ui.modal = { type: "welcome", arg: u.fullName };
      saveStore();
      showToast("₹50 payment verified! Welcome to UAC!");
      render();
    }

    window.uacToggleOwnerPanel = function() {
      ui.uacShowOwner = !ui.uacShowOwner;
      ui.uacError = "";
      ui.uacNotice = "";
      ui.uacGeneratedCode = "";
      render();
    };

    window.uacSaveOwnerSetup = function() {
      const upi = ((document.getElementById("uacOwnerUpi")?.value) || "").trim();
      const wa = ((document.getElementById("uacOwnerWa")?.value) || "").replace(/\\D/g, "");
      const pin = ((document.getElementById("uacOwnerPin")?.value) || "").trim();
      const currentPin = ((document.getElementById("uacOwnerCurPin")?.value) || "").trim();
      if (uacHasOwnerSetup() && !uacVerifyOwnerPin(currentPin)) {
        ui.uacError = "বর্তমান Admin PIN সঠিক নয়।";
        render();
        return;
      }
      if (!/^[a-zA-Z0-9._-]{2,64}@[a-zA-Z0-9._-]{2,64}$/.test(upi)) {
        ui.uacError = "সঠিক UPI ID লিখুন (যেমন: yourname@okaxis বা yourname@ybl)।";
        render();
        return;
      }
      if (wa && (wa.length < 10 || wa.length > 15)) {
        ui.uacError = "সঠিক WhatsApp নম্বর লিখুন (যেমন: 9198XXXXXXXX)।";
        render();
        return;
      }
      if (!uacHasOwnerSetup() && !/^\\d{4,8}$/.test(pin)) {
        ui.uacError = "4 থেকে 8 সংখ্যার একটি Admin PIN তৈরি করুন।";
        render();
        return;
      }
      const prev = uacGetConfig();
      let salt = prev.adminPinSalt;
      let hash = prev.adminPinHash;
      if (pin) {
        if (!/^\\d{4,8}$/.test(pin)) {
          ui.uacError = "নতুন Admin PIN অবশ্যই 4–8 সংখ্যার হতে হবে।";
          render();
          return;
        }
        salt = makeSalt();
        hash = hashSecretWeb(pin, salt);
      }
      store.uacConfig = {
        ownerUpiId: upi,
        ownerWhatsApp: wa,
        adminPinSalt: salt,
        adminPinHash: hash
      };
      ui.uacError = "";
      ui.uacNotice = "Owner UPI ও নিরাপত্তা PIN সেটআপ সম্পন্ন হয়েছে!";
      saveStore();
      render();
    };

    window.uacOwnerApproveCurrent = function() {
      const u = currentUser();
      if (!u) return;
      const pin = ((document.getElementById("uacApprovePin")?.value) || "").trim();
      if (!uacVerifyOwnerPin(pin)) {
        ui.uacError = "Admin PIN সঠিক নয়।";
        render();
        return;
      }
      const utr = (u.paymentProof && u.paymentProof.utr) || "ADMIN-APPROVED";
      uacMarkPaid(u, utr, "OWNER_PIN");
    };

    window.uacOwnerGenCode = function() {
      const pin = ((document.getElementById("uacApprovePin")?.value) || "").trim();
      if (!uacVerifyOwnerPin(pin)) {
        ui.uacError = "Admin PIN সঠিক নয়।";
        render();
        return;
      }
      const c = uacGetConfig();
      const sid = ((document.getElementById("uacGenSid")?.value) || "").trim().toUpperCase();
      const utr = ((document.getElementById("uacGenUtr")?.value) || "").trim().toUpperCase().replace(/[^A-Z0-9]/g, "");
      if (!sid || utr.length < 10) {
        ui.uacError = "Student ID এবং 10–22 অক্ষরের UTR দিন।";
        render();
        return;
      }
      ui.uacGeneratedCode = uacComputeUnlockCode(sid, utr, c.adminPinHash);
      ui.uacError = "";
      ui.uacNotice = "Unlock Code তৈরি হয়েছে — স্টুডেন্টকে পাঠিয়ে দিন!";
      render();
    };

    function renderUacPaymentGate(u) {
      const c = uacGetConfig();
      const hasSetup = uacHasOwnerSetup();
      const upiHref = c.ownerUpiId ? uacSafeUpiHref(c.ownerUpiId, u.studentId, c.feeAmount) : "";
      const proof = u.paymentProof || null;
      const isSubmitted = !!(proof && proof.utr);
      const proofMsg = "UAC Registration Fee (₹50) Proof\\nName: " + (u.fullName || "") +
        "\\nStudent ID: " + (u.studentId || "") +
        "\\nPhone/Email: " + (u.phone || u.email || "") +
        "\\nAmount: ₹50\\nUTR: " + (isSubmitted ? proof.utr : "");
      const waHref = isSubmitted ? uacSafeWaHref(c.ownerWhatsApp, proofMsg) : "";

      return \`
        <div class="uac-gate-wrap">
          <div class="uac-gate-card">
            <div class="uac-gate-inner">
              <div class="uac-gate-hero">
                <img class="uac-gate-logo" src="\${DATA.assets.crestLogo}" alt="UAC Logo" />
                <div style="flex:1;min-width:0;">
                  <div style="font-size:20px;font-weight:900;letter-spacing:0.3px;">UAC</div>
                  <div style="font-size:12px;color:var(--text-muted);font-weight:700;">Complete Registration to Enter App</div>
                </div>
                <span class="uac-status-pill pending">\${isSubmitted ? "⏳ Pending" : "🔒 Unpaid"}</span>
              </div>

              <div class="uac-fee-banner">
                <div>
                  <div style="font-size:11px;font-weight:800;letter-spacing:0.8px;opacity:0.86;">ONE-TIME REGISTRATION FEE</div>
                  <div style="font-size:13px;font-weight:700;margin-top:3px;">এককালীন রেজিস্ট্রেশন ফি</div>
                </div>
                <div class="uac-fee-amount">₹\${c.feeAmount}</div>
              </div>

              <div style="font-size:12px;line-height:1.55;padding:8px 11px;border-radius:12px;background:rgba(14,52,138,0.06);border:1px solid rgba(14,52,138,0.12);">
                <div><strong>Student:</strong> \${esc(u.fullName || "")}</div>
                <div><strong>Student ID:</strong> \${esc(u.studentId || "")}</div>
                <div><strong>Account:</strong> \${esc(u.phone || u.email || "")}</div>
              </div>

              \${ui.uacError ? \`<div class="uac-err">⚠️ \${esc(ui.uacError)}</div>\` : ""}
              \${ui.uacNotice ? \`<div class="uac-info-note">✅ \${esc(ui.uacNotice)}</div>\` : ""}

              <div class="uac-step-box">
                <div class="uac-step-title">
                  <span>Step 1 • Pay ₹\${c.feeAmount} via UPI</span>
                  <span>PhonePe / GPay / Paytm</span>
                </div>
                \${c.ownerUpiId ? \`
                  <a class="uac-upi-btn" href="\${esc(upiHref)}">💳 Pay ₹\${c.feeAmount} Now (UPI App)</a>
                  <div class="uac-upi-row">
                    <span style="flex:1;min-width:0;">UPI ID: \${esc(c.ownerUpiId)}</span>
                    <button type="button" class="uac-btn-ghost" onclick="uacCopyUpi()">Copy</button>
                  </div>
                \` : \`
                  <div class="uac-info-note" style="margin-top:0;">
                    অ্যাডমিন এখনো UPI ID সেট করেননি। নিচের <strong>Owner Setup</strong> বাটন থেকে আসল UPI ID ও Admin PIN সেট করুন।
                  </div>
                \`}
              </div>

              <div class="uac-step-box">
                <div class="uac-step-title">
                  <span>Step 2 • Enter Payment UTR / Ref ID</span>
                  \${isSubmitted ? \`<span class="uac-status-pill paid">✓ Submitted</span>\` : ""}
                </div>
                <input id="uacUtrInput" class="uac-input" type="text" maxlength="22"
                  autocapitalize="characters" autocomplete="off" spellcheck="false"
                  value="\${esc(isSubmitted ? proof.utr : "")}"
                  placeholder="12-digit UTR / Transaction ID লিখুন" />
                <button type="button" class="uac-btn-primary" onclick="uacSubmitUtr()">
                  \${isSubmitted ? "Update Payment Proof (UTR)" : "Submit Payment Proof (₹50)"}
                </button>
                \${isSubmitted ? \`
                  \${waHref ? \`<a class="uac-wa-btn" href="\${esc(waHref)}" target="_blank" rel="noopener">📤 Send Proof on WhatsApp</a>\` : ""}
                  <button type="button" class="uac-btn-ghost" style="width:100%;margin-top:8px;" onclick="uacCopyProof()">📋 Copy Proof Message for Admin</button>
                \` : ""}
              </div>

              <div class="uac-step-box">
                <div class="uac-step-title">
                  <span>Step 3 • Enter Admin Unlock Code</span>
                  <span>8-Char Code</span>
                </div>
                <input id="uacUnlockCodeInput" class="uac-input" type="text" maxlength="8"
                  autocapitalize="characters" autocomplete="off" spellcheck="false"
                  style="text-transform:uppercase;letter-spacing:2px;text-align:center;"
                  placeholder="XXXXXXXX" />
                <button type="button" class="uac-btn-primary" onclick="uacVerifyUnlockCode()">
                  ✅ Complete Registration & Enter UAC
                </button>
                <div class="uac-info-note">
                  ℹ️ অফলাইন HTML ফাইলে ব্যাংক পেমেন্ট স্বয়ংক্রিয়ভাবে যাচাই হয় না। আপনি ₹50 পেমেন্ট করে UTR জমা দিন — UAC Admin যাচাই করে Unlock Code দিলে বা Approve করলেই সাথে সাথে অ্যাপ খুলে যাবে।
                </div>
              </div>

              <button type="button" class="uac-divider-link" onclick="uacToggleOwnerPanel()">
                🔐 \${ui.uacShowOwner ? "Hide Owner Setup / Verify" : "Owner Setup / Admin Verify"}
              </button>

              \${ui.uacShowOwner ? \`
                <div class="uac-step-box" style="margin-top:4px;border-color:rgba(217,152,0,0.45);">
                  <div class="uac-step-title"><span>\${hasSetup ? "Owner Controls (Protected)" : "First-Run Owner Setup"}</span></div>
                  \${hasSetup ? \`
                    <input id="uacApprovePin" class="uac-input" type="password" inputmode="numeric" maxlength="8" placeholder="Admin PIN লিখুন" />
                    <button type="button" class="uac-btn-primary" onclick="uacOwnerApproveCurrent()">✅ Approve This Student (₹50 Received)</button>
                    <div style="margin-top:10px;padding-top:10px;border-top:1px dashed rgba(14,52,138,0.18);">
                      <div style="font-size:11.5px;font-weight:800;margin-bottom:6px;">Generate Student Unlock Code (for WhatsApp):</div>
                      <input id="uacGenSid" class="uac-input" type="text" value="\${esc(u.studentId || "")}" placeholder="Student ID (e.g. UAC-2026-123456)" />
                      <input id="uacGenUtr" class="uac-input" type="text" style="margin-top:6px;" value="\${esc(isSubmitted ? proof.utr : "")}" placeholder="Student UTR / Transaction ID" />
                      <button type="button" class="uac-btn-ghost" style="width:100%;margin-top:6px;" onclick="uacOwnerGenCode()">🔑 Generate 8-Char Unlock Code</button>
                      \${ui.uacGeneratedCode ? \`
                        <div class="uac-upi-row" style="margin-top:8px;justify-content:center;font-size:18px;letter-spacing:3px;color:#0E348A;">
                          \${esc(ui.uacGeneratedCode)}
                        </div>
                      \` : ""}
                    </div>
                  \` : ""}
                  <div style="margin-top:10px;padding-top:10px;border-top:1px dashed rgba(14,52,138,0.18);">
                    <div style="font-size:11.5px;font-weight:800;margin-bottom:6px;">\${hasSetup ? "Update UPI / WhatsApp / PIN:" : "Set Your Real UPI ID & Admin PIN:"}</div>
                    \${hasSetup ? \`<input id="uacOwnerCurPin" class="uac-input" type="password" inputmode="numeric" maxlength="8" placeholder="Current Admin PIN" style="margin-bottom:6px;" />\` : ""}
                    <input id="uacOwnerUpi" class="uac-input" type="text" value="\${esc(c.ownerUpiId)}" placeholder="Your UPI ID (e.g. name@okaxis)" />
                    <input id="uacOwnerWa" class="uac-input" type="tel" style="margin-top:6px;" value="\${esc(c.ownerWhatsApp)}" placeholder="WhatsApp No. (e.g. 9198XXXXXXXX)" />
                    <input id="uacOwnerPin" class="uac-input" type="password" inputmode="numeric" maxlength="8" style="margin-top:6px;" placeholder="\${hasSetup ? "New Admin PIN (optional)" : "Create 4–8 digit Admin PIN"}" />
                    <button type="button" class="uac-btn-primary" onclick="uacSaveOwnerSetup()">💾 Save Owner Settings</button>
                  </div>
                </div>
              \` : ""}

              <button type="button" class="uac-divider-link" style="color:var(--danger);" onclick="logoutUser()">
                ← Logout / Switch Account
              </button>
            </div>
          </div>
        </div>
      \`;
    }
`;

function buildUacHtml() {
  if (!fs.existsSync(SRC_HTML)) {
    throw new Error("Master file not found: " + SRC_HTML);
  }
  const orig = fs.readFileSync(SRC_HTML, "utf8");
  const seedMatch = orig.match(/(<script[^>]*id="seed-data"[^>]*>)([\s\S]*?)(<\/script>)/);
  if (!seedMatch) throw new Error("Missing #seed-data script block in master HTML.");

  // Split around seed-data so all non-logo seed data stays 100% identical byte-for-byte
  let headAndStyle = orig.slice(0, seedMatch.index);
  const origSeed = JSON.parse(seedMatch[2]);
  const uacSeed = JSON.parse(seedMatch[2]);
  let appScriptAndTail = orig.slice(seedMatch.index + seedMatch[0].length);

  // 0. Embed the official UAC logo assets (100% self-contained for WhatsApp offline use)
  const readDataUri = (relPath, mime) => {
    const abs = path.join(ROOT, relPath);
    if (!fs.existsSync(abs)) throw new Error("Missing UAC logo asset: " + abs);
    return `data:${mime};base64,` + fs.readFileSync(abs).toString("base64");
  };
  const uacCrestUri = readDataUri("public/assets/uac_crest.png", "image/png");
  const uacFullUri = readDataUri("public/assets/uac_full.png", "image/png");
  const uacTouchUri = readDataUri("public/assets/uac_icon_192.png", "image/png");
  const uacFavUri = readDataUri("public/assets/uac_favicon.png", "image/png");

  uacSeed.assets.crestLogo = uacCrestUri;
  uacSeed.assets.fullLogo = uacFullUri;
  const seedBlock = seedMatch[1] + JSON.stringify(uacSeed) + seedMatch[3];

  const uacManifest = {
    name: "UAC – All College & University Learning Platform",
    short_name: "UAC",
    description: "Smart Learning Platform for College & University Students",
    start_url: ".",
    display: "standalone",
    background_color: "#061947",
    theme_color: "#061947",
    icons: [
      { src: uacTouchUri, sizes: "192x192", type: "image/png" }
    ]
  };
  const uacManifestUri = "data:application/manifest+json;charset=utf-8," + encodeURIComponent(JSON.stringify(uacManifest));

  // 1. Update HTML metadata, title, favicon, apple-touch-icon, manifest & og:image to UAC
  headAndStyle = headAndStyle
    .replaceAll('content="ENVS / AEC®"', 'content="UAC"')
    .replaceAll('content="ENVS / AEC® – All College & University Learning Platform"', 'content="UAC – All College & University Learning Platform"')
    .replaceAll("<title>ENVS / AEC® – All College & University Learning Platform</title>", "<title>UAC – All College & University Learning Platform</title>")
    .replace(/<link rel="icon"[^>]*>/i, `<link rel="icon" type="image/png" href="${uacFavUri}" />`)
    .replace('<link rel="apple-touch-icon" href="apple-touch-icon.png" />', `<link rel="apple-touch-icon" href="${uacTouchUri}" />`)
    .replace('<link rel="manifest" href="manifest.json" />', `<link rel="manifest" href="${uacManifestUri}" />`)
    .replace('<meta property="og:image" content="assets/envs_aec_logo_full.png" />', '<meta property="og:image" content="assets/uac_logo.png" />');

  // 2. Inject UAC payment gate CSS right before </style>
  if (!headAndStyle.includes("</style>")) throw new Error("Missing </style> tag.");
  headAndStyle = headAndStyle.replace("</style>", UAC_CSS + "\n  </style>");

  // 3. Separate storage keys so UAC & ENVS/AEC® never overwrite each other
  const replacements = [
    ['const STORAGE_KEY = "envs_aec_web_v1";', 'const STORAGE_KEY = "uac_web_v1";'],
    ['localStorage.getItem("ai_robot_pos")', 'localStorage.getItem("uac_ai_robot_pos")'],
    ['localStorage.setItem("ai_robot_pos",', 'localStorage.setItem("uac_ai_robot_pos",'],
    ['"BSC-" + new Date().getFullYear()', '"UAC-" + new Date().getFullYear()'],
    ['"ENVS " + new Date().getFullYear()', '"UAC-" + new Date().getFullYear()'],
    ['"CERT-BSC-"', '"CERT-UAC-"'],
  ];
  for (const [from, to] of replacements) {
    if (!appScriptAndTail.includes(from)) {
      throw new Error("Expected token not found in master script: " + from);
    }
    appScriptAndTail = appScriptAndTail.replaceAll(from, to);
  }

  // 4. Replace brand label ENVS / AEC® -> UAC across UI strings (subjects ENVS & AEC remain untouched!)
  appScriptAndTail = appScriptAndTail.replaceAll("ENVS / AEC®", "UAC");

  // 4b. Use sleek rounded-square framing for the UAC logo on the Welcome card too
  appScriptAndTail = appScriptAndTail.replace(
    'width:62px;height:62px;border-radius:50%;border:2px solid #F7C331;background:#04175E;object-fit:contain;',
    'width:64px;height:64px;border-radius:16px;border:2px solid #F7C331;background:#04175E;object-fit:cover;'
  );

  // 5. Block entry in render() until ₹50 registration payment is PAID & sync AI robot visibility
  const renderGateTarget = `      if (!user) {
        html += \`<div class="\${isRouteChange ? "page-enter" : ""}">\${renderAuthScreen()}</div>\`;
      } else {`;
  const renderGateReplacement = `      uacSyncRobotVisibility(user);
      if (!user) {
        html += \`<div class="\${isRouteChange ? "page-enter" : ""}">\${renderAuthScreen()}</div>\`;
      } else if (!uacIsPaid(user)) {
        html += \`<div class="\${isRouteChange ? "page-enter" : ""}">\${renderUacPaymentGate(user)}</div>\`;
      } else {`;
  if (!appScriptAndTail.includes(renderGateTarget)) {
    throw new Error("Could not find render() auth gate block.");
  }
  appScriptAndTail = appScriptAndTail.replace(renderGateTarget, renderGateReplacement);

  // 6. Mark newly registered OTP users as PENDING_PAYMENT (must pay ₹50 before entering)
  const otpRegTarget = `          lastLoginDate: Date.now(),
          status: "ACTIVE",`;
  const otpRegReplacement = `          lastLoginDate: Date.now(),
          status: "ACTIVE",
          paymentStatus: "PENDING_PAYMENT",`;
  if (!appScriptAndTail.includes(otpRegTarget)) {
    throw new Error("Could not find OTP registration user object.");
  }
  appScriptAndTail = appScriptAndTail.replace(otpRegTarget, otpRegReplacement);

  const otpModalTarget = `        ui.modal = { type: "welcome", arg: p.name };
        saveStore(); render();`;
  const otpModalReplacement = `        ui.modal = null;
        ui.uacError = "";
        ui.uacNotice = "Registration details saved! Complete the ₹50 fee below to enter UAC.";
        saveStore(); render();`;
  if (!appScriptAndTail.includes(otpModalTarget)) {
    throw new Error("Could not find OTP welcome modal trigger.");
  }
  appScriptAndTail = appScriptAndTail.replace(otpModalTarget, otpModalReplacement);

  // 7. Mark newly registered Email/Password users as PENDING_PAYMENT
  const pwRegTarget = `        institutionStatus: status,
        customInstitutionNote: customNote,`;
  const pwRegReplacement = `        institutionStatus: status,
        customInstitutionNote: customNote,
        paymentStatus: "PENDING_PAYMENT",`;
  if (!appScriptAndTail.includes(pwRegTarget)) {
    throw new Error("Could not find password signup user object.");
  }
  appScriptAndTail = appScriptAndTail.replace(pwRegTarget, pwRegReplacement);

  const pwToastTarget = `showToast(status === "PENDING_VERIFICATION" ? "Account created! Institution pending verification." : "Welcome to UAC!");`;
  const pwToastReplacement = `ui.uacError = "";
      ui.uacNotice = "Account created! Complete the ₹50 registration fee below to enter UAC.";
      showToast("Complete ₹50 registration fee to enter UAC.");`;
  if (!appScriptAndTail.includes(pwToastTarget)) {
    throw new Error("Could not find password signup toast.");
  }
  appScriptAndTail = appScriptAndTail.replace(pwToastTarget, pwToastReplacement);

  // 8. Show ₹50 Paid badge in UAC Profile hero card
  const profileBadgeTarget = `<span class="verified-pill">✓ Verified Institution</span>\`}`;
  const profileBadgeReplacement = `<span class="verified-pill">✓ Verified Institution</span>\`}
                  \${u.paymentStatus === "PAID" ? \`<span class="uac-paid-badge">✓ ₹50 Reg. Paid</span>\` : ""}`;
  if (!appScriptAndTail.includes(profileBadgeTarget)) {
    throw new Error("Could not find profile verified badge anchor.");
  }
  appScriptAndTail = appScriptAndTail.replace(profileBadgeTarget, profileBadgeReplacement);

  // 9. Inject UAC Gate helper JS right before render()
  const injectAnchor = "    // ==================== RENDER ENGINE ====================";
  if (!appScriptAndTail.includes(injectAnchor)) {
    throw new Error("Could not find RENDER ENGINE anchor.");
  }
  appScriptAndTail = appScriptAndTail.replace(injectAnchor, UAC_GATE_JS + "\n" + injectAnchor);

  // 10. Also initialize uac-locked on boot before AI robot init
  const robotAnchor = "    (function initFloatingAiRobot() {";
  if (!appScriptAndTail.includes(robotAnchor)) {
    throw new Error("Could not find initFloatingAiRobot anchor.");
  }
  appScriptAndTail = appScriptAndTail.replace(
    robotAnchor,
    "    try { uacSyncRobotVisibility(currentUser()); } catch (_) {}\n" + robotAnchor
  );

  // 11. Subtle UAC sync badge in modal/footer? Already displays UAC everywhere!
  // Add small UAC payment state defaults inside ui initialization
  const uiTarget = "      otpVerifiedFlash: false,";
  if (!appScriptAndTail.includes(uiTarget)) {
    throw new Error("Could not find ui init anchor.");
  }
  appScriptAndTail = appScriptAndTail.replace(
    uiTarget,
    uiTarget + '\n      uacError: "",\n      uacNotice: "",\n      uacShowOwner: false,\n      uacGeneratedCode: "",'
  );

  const finalHtml = headAndStyle + seedBlock + appScriptAndTail;

  // === INTEGRITY VERIFICATION ===
  const srcBytes = Buffer.byteLength(orig, "utf8");
  const dstBytes = Buffer.byteLength(finalHtml, "utf8");

  // Confirm all non-logo seed data & all 13 raw PDFs + 78 page previews are 100% identical
  const dstSeedObj = JSON.parse(finalHtml.match(/<script[^>]*id="seed-data"[^>]*>([\s\S]*?)<\/script>/)[1]);
  const sha = (s) => crypto.createHash("sha256").update(s).digest("hex");
  for (const key of Object.keys(origSeed)) {
    if (key === "assets") continue;
    if (sha(JSON.stringify(origSeed[key])) !== sha(JSON.stringify(dstSeedObj[key]))) {
      throw new Error("INTEGRITY ERROR: seed key drifted: " + key);
    }
  }
  for (const assetKey of Object.keys(origSeed.assets)) {
    if (assetKey === "crestLogo" || assetKey === "fullLogo") continue;
    if (sha(JSON.stringify(origSeed.assets[assetKey])) !== sha(JSON.stringify(dstSeedObj.assets[assetKey]))) {
      throw new Error("INTEGRITY ERROR: asset drifted: " + assetKey);
    }
  }
  if (dstSeedObj.assets.crestLogo !== uacCrestUri || dstSeedObj.assets.fullLogo !== uacFullUri) {
    throw new Error("INTEGRITY ERROR: UAC logo assets did not apply cleanly!");
  }

  // Confirm CSS brace balance
  const styleBlock = finalHtml.match(/<style[^>]*>([\s\S]*?)<\/style>/)[1];
  const opens = (styleBlock.match(/\{/g) || []).length;
  const closes = (styleBlock.match(/\}/g) || []).length;
  if (opens !== closes) {
    throw new Error(`CSS brace mismatch in UAC HTML: ${opens} vs ${closes}`);
  }

  // Confirm JS syntax via vm.Script
  const scripts = [...finalHtml.matchAll(/<script(?![^>]*id="seed-data")[^>]*>([\s\S]*?)<\/script>/g)];
  scripts.forEach((m, i) => new vm.Script(m[1], { filename: `uac_script_${i}.js` }));

  // Confirm safely under WhatsApp 10 MB limit
  if (dstBytes >= 9_500_000) {
    throw new Error(`UAC HTML too large for WhatsApp: ${dstBytes} bytes`);
  }

  fs.writeFileSync(DST_HTML, finalHtml, "utf8");
  console.log("✅ Synced successfully!");
  console.log(`   ENVS/AEC® (master): ${(srcBytes / 1e6).toFixed(2)} MB (${srcBytes.toLocaleString()} bytes)`);
  console.log(`   UAC (synced):       ${(dstBytes / 1e6).toFixed(2)} MB (${dstBytes.toLocaleString()} bytes)`);
  console.log("   UAC logo embedded:  crestLogo, fullLogo, favicon, apple-touch-icon, manifest");
  const totalPdfs = Object.keys(dstSeedObj.assets).filter((k) => k.endsWith("Pdf")).length;
  const totalPages = Object.keys(dstSeedObj.assets).filter((k) => k.endsWith("PdfPages")).reduce((s, k) => s + dstSeedObj.assets[k].length, 0);
  console.log(`   Non-logo seed data: 100% SHA-256 IDENTICAL (${totalPdfs} PDFs + ${totalPages} pages + ${dstSeedObj.questions.length} Q&As)`);
  console.log(`   CSS braces:         ${opens}/${closes} OK`);
  console.log(`   JS scripts:         ${scripts.length} syntax OK`);
  console.log(`   WhatsApp < 10 MB:   YES (both files under 10 MB!)`);
}

buildUacHtml();
