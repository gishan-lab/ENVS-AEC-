/**
 * ENVS / AEC® — Free Automatic Student Registration Notification Web App
 *
 * Host this script in Google Apps Script (https://script.google.com) under the admin Google account:
 *   rahulgazi844@gmail.com
 *
 * SETUP INSTRUCTIONS:
 * 1. Go to https://script.google.com -> New Project -> name it "ENVS_AEC_Registration_Notifier".
 * 2. Paste this entire file into Code.gs and save.
 * 3. In Project Settings -> Script Properties, add:
 *      - ADMIN_EMAIL      = rahulgazi844@gmail.com
 *      - WEBHOOK_SECRET   = <generate a strong random secret, and put the SAME value in AI Studio Secrets>
 *    (Or run setupScriptProperties() once from the Apps Script editor.)
 * 4. Click Deploy -> New deployment -> Select type: "Web app":
 *      - Description: ENVS / AEC Registration Notifier v1
 *      - Execute as: Me (rahulgazi844@gmail.com)
 *      - Who has access: Anyone (requests are still protected by WEBHOOK_SECRET)
 * 5. Authorize Gmail permissions when prompted.
 * 6. Copy the generated Web app URL (https://script.google.com/macros/s/.../exec) and set
 *    REGISTRATION_APPS_SCRIPT_URL and REGISTRATION_WEBHOOK_SECRET in AI Studio Secrets.
 */

var DEFAULT_ADMIN_EMAIL = "rahulgazi844@gmail.com";
var EMAIL_SUBJECT = "New Student Registration \u2013 ENVS / AEC\u00AE";
var DEDUP_PROP_PREFIX = "sent_reg_";

function doPost(e) {
  var lock = LockService.getScriptLock();
  try {
    lock.waitLock(15000);

    if (!e || !e.postData || !e.postData.contents) {
      return jsonResponse(false, "FAILED", false, "Empty POST body.");
    }

    var payload;
    try {
      payload = JSON.parse(e.postData.contents);
    } catch (parseErr) {
      return jsonResponse(false, "FAILED", false, "Invalid JSON payload.");
    }

    var props = PropertiesService.getScriptProperties();
    var configuredSecret = (props.getProperty("WEBHOOK_SECRET") || "").trim();
    if (!configuredSecret) {
      return jsonResponse(
        false,
        "FAILED",
        false,
        "WEBHOOK_SECRET is not configured in Apps Script Script Properties."
      );
    }

    var incomingSecret = String(payload.secretToken || "").trim();
    if (!constantTimeEquals(incomingSecret, configuredSecret)) {
      return jsonResponse(false, "FAILED", false, "Unauthorized: invalid webhook secret.");
    }

    // Validate required non-sensitive fields (explicitly ignores DOB / OTP / passwords)
    var registrationId = sanitizeText(payload.registrationId, 80);
    var studentName = sanitizeText(payload.studentName, 120);
    var studentId = sanitizeText(payload.studentId, 60);
    var mobileNumber = sanitizeText(payload.mobileNumber, 30);
    var registrationDateTime = sanitizeText(payload.registrationDateTime, 80);
    var courseName = sanitizeText(payload.courseName, 120);
    var semesterTitle = sanitizeText(payload.semesterTitle, 80);

    if (!registrationId || !studentName || !studentId || !mobileNumber) {
      return jsonResponse(
        false,
        "FAILED",
        false,
        "Missing required registration fields (registrationId, studentName, studentId, mobileNumber)."
      );
    }

    // Duplicate prevention via ScriptCache (fast) + ScriptProperties (durable)
    var cache = CacheService.getScriptCache();
    var dedupKey = DEDUP_PROP_PREFIX + registrationId;
    if (cache.get(dedupKey) || props.getProperty(dedupKey)) {
      return jsonResponse(
        true,
        "SENT",
        true,
        "Duplicate suppressed: registration notification was already delivered."
      );
    }

    var remainingQuota = MailApp.getRemainingDailyQuota();
    if (remainingQuota <= 0) {
      return jsonResponse(
        false,
        "FAILED",
        false,
        "Gmail daily free sending quota reached. Retry later from Super Admin dashboard."
      );
    }

    var adminEmail = (props.getProperty("ADMIN_EMAIL") || DEFAULT_ADMIN_EMAIL).trim();
    var courseSemesterLine = buildCourseSemesterLine(courseName, semesterTitle);

    var emailBodyLines = [
      "New Student Registration \u2013 ENVS / AEC\u00AE",
      "====================================================",
      "",
      "Student Name: " + studentName,
      "Student ID: " + studentId,
      "Registered Mobile Number: " + mobileNumber,
      "Registration Date and Time: " + (registrationDateTime || new Date().toLocaleString()),
      courseSemesterLine ? ("Course & Semester: " + courseSemesterLine) : "Course & Semester: Standard Enrollment",
      "Reference Log ID: " + registrationId,
      "",
      "----------------------------------------------------",
      "Privacy Note: Sensitive fields such as full Date of Birth are excluded from this alert.",
      "Sent automatically via ENVS / AEC\u00AE Registration Notification System."
    ];

    GmailApp.sendEmail(adminEmail, EMAIL_SUBJECT, emailBodyLines.join("\n"));

    var sentAt = new Date().toISOString();
    cache.put(dedupKey, sentAt, 21600); // 6 hours
    props.setProperty(dedupKey, sentAt);
    pruneOldDedupProperties(props);

    return jsonResponse(true, "SENT", false, "Notification email delivered to " + adminEmail, sentAt);
  } catch (err) {
    return jsonResponse(false, "FAILED", false, "Apps Script error: " + String(err));
  } finally {
    try {
      lock.releaseLock();
    } catch (_) {}
  }
}

function doGet() {
  return ContentService.createTextOutput(
    JSON.stringify({
      ok: true,
      service: "ENVS / AEC\u00AE Registration Notification Webhook",
      recipient: PropertiesService.getScriptProperties().getProperty("ADMIN_EMAIL") || DEFAULT_ADMIN_EMAIL
    })
  ).setMimeType(ContentService.MimeType.JSON);
}

function buildCourseSemesterLine(courseName, semesterTitle) {
  var parts = [];
  if (courseName) parts.push(courseName);
  if (semesterTitle) parts.push(semesterTitle);
  return parts.join(" \u2022 ");
}

function sanitizeText(value, maxLen) {
  if (value === null || value === undefined) return "";
  return String(value)
    .replace(/[\r\n\t]+/g, " ")
    .trim()
    .slice(0, maxLen);
}

function constantTimeEquals(a, b) {
  if (!a || !b || a.length !== b.length) return false;
  var diff = 0;
  for (var i = 0; i < a.length; i++) {
    diff |= a.charCodeAt(i) ^ b.charCodeAt(i);
  }
  return diff === 0;
}

function pruneOldDedupProperties(props) {
  var all = props.getProperties();
  var sentKeys = [];
  for (var key in all) {
    if (key.indexOf(DEDUP_PROP_PREFIX) === 0) {
      sentKeys.push({ key: key, ts: all[key] || "" });
    }
  }
  if (sentKeys.length <= 250) return;
  sentKeys.sort(function (a, b) {
    return a.ts < b.ts ? -1 : a.ts > b.ts ? 1 : 0;
  });
  var toDelete = sentKeys.length - 200;
  for (var i = 0; i < toDelete; i++) {
    props.deleteProperty(sentKeys[i].key);
  }
}

function jsonResponse(ok, status, duplicate, message, sentAt) {
  var out = {
    ok: Boolean(ok),
    status: status,
    duplicate: Boolean(duplicate),
    message: message
  };
  if (sentAt) out.sentAt = sentAt;
  return ContentService.createTextOutput(JSON.stringify(out)).setMimeType(
    ContentService.MimeType.JSON
  );
}

/**
 * Optional one-time helper: run once from Apps Script editor to verify Gmail quota & default recipient.
 */
function setupScriptProperties() {
  var props = PropertiesService.getScriptProperties();
  if (!props.getProperty("ADMIN_EMAIL")) {
    props.setProperty("ADMIN_EMAIL", DEFAULT_ADMIN_EMAIL);
  }
  if (!props.getProperty("WEBHOOK_SECRET")) {
    var generated = Utilities.getUuid().replace(/-/g, "");
    props.setProperty("WEBHOOK_SECRET", generated);
    Logger.log("Generated WEBHOOK_SECRET (copy to AI Studio Secrets): " + generated);
  } else {
    Logger.log("WEBHOOK_SECRET already set.");
  }
  Logger.log("Remaining daily Gmail quota: " + MailApp.getRemainingDailyQuota());
}
