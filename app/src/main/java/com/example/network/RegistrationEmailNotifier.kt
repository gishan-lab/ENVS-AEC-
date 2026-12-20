package com.example.network

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object WelcomeMessageTemplates {
    const val WELCOME_NOTIFICATION_TITLE = "ENVS / AEC®-এ আন্তরিক স্বাগতম! ❤️"

    fun buildBengaliWelcomeMessage(studentName: String): String {
        val cleanName = studentName.trim().ifBlank { "শিক্ষার্থী" }
        return """
প্রিয় $cleanName,

ENVS / AEC®-এ তোমাকে আন্তরিক স্বাগতম! ❤️

তোমার শিক্ষাজীবনের নতুন যাত্রায় আমরা তোমার পাশে আছি।

এখানে রয়েছে Study Notes, Chapter-wise PDF, Mock Tests, Practice Questions এবং আরও অনেক শিক্ষামূলক সুবিধা।

মন দিয়ে পড়াশোনা করো, নিজের স্বপ্নের দিকে এগিয়ে চলো।

তোমার প্রতিটি সাফল্য আমাদের কাছে গুরুত্বপূর্ণ।

শুভকামনায়,
Rahul Gazi
Creator – ENVS / AEC®
        """.trimIndent()
    }
}

object RegistrationEmailConstants {
    const val ADMIN_RECIPIENT_EMAIL = "rahulgazi844@gmail.com"
    const val EMAIL_SUBJECT = "New Student Registration – ENVS / AEC®"
    const val STATUS_PENDING = "PENDING"
    const val STATUS_SENT = "SENT"
    const val STATUS_FAILED = "FAILED"
}

/**
 * Intentionally excludes sensitive fields such as full Date of Birth, OTP codes,
 * password hashes, or session credentials.
 */
data class RegistrationEmailPayload(
    val registrationId: String,
    val studentName: String,
    val studentId: String,
    val mobileNumber: String,
    val registrationDateTime: String,
    val courseName: String = "",
    val semesterTitle: String = "",
    val recipientEmail: String = RegistrationEmailConstants.ADMIN_RECIPIENT_EMAIL,
    val subject: String = RegistrationEmailConstants.EMAIL_SUBJECT
) {
    fun toJsonString(secretToken: String): String {
        fun esc(value: String): String = buildString {
            append('"')
            for (ch in value) {
                when (ch) {
                    '\\' -> append("\\\\")
                    '"' -> append("\\\"")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    else -> {
                        if (ch.code < 0x20) {
                            append("\\u%04x".format(ch.code))
                        } else {
                            append(ch)
                        }
                    }
                }
            }
            append('"')
        }
        return buildString {
            append('{')
            append("\"registrationId\":").append(esc(registrationId)).append(',')
            append("\"studentName\":").append(esc(studentName)).append(',')
            append("\"studentId\":").append(esc(studentId)).append(',')
            append("\"mobileNumber\":").append(esc(mobileNumber)).append(',')
            append("\"registrationDateTime\":").append(esc(registrationDateTime)).append(',')
            append("\"courseName\":").append(esc(courseName)).append(',')
            append("\"semesterTitle\":").append(esc(semesterTitle)).append(',')
            append("\"recipientEmail\":").append(esc(recipientEmail)).append(',')
            append("\"subject\":").append(esc(subject)).append(',')
            append("\"secretToken\":").append(esc(secretToken))
            append('}')
        }
    }
}

data class RegistrationDispatchResult(
    val isSent: Boolean,
    val status: String,
    val message: String,
    val duplicateSuppressed: Boolean = false,
    val sentAtMillis: Long? = null
)

interface RegistrationEmailSender {
    fun isConfigured(): Boolean
    suspend fun sendRegistrationAlert(payload: RegistrationEmailPayload): RegistrationDispatchResult
}

class AppsScriptRegistrationEmailSender(
    private val endpointUrlProvider: () -> String = { BuildConfig.REGISTRATION_APPS_SCRIPT_URL.trim() },
    private val secretTokenProvider: () -> String = { BuildConfig.REGISTRATION_WEBHOOK_SECRET.trim() },
    private val connectTimeoutMs: Int = 10_000,
    private val readTimeoutMs: Int = 12_000
) : RegistrationEmailSender {

    override fun isConfigured(): Boolean {
        val url = endpointUrlProvider()
        val secret = secretTokenProvider()
        return url.startsWith("https://") &&
            !url.contains("YOUR_", ignoreCase = true) &&
            secret.isNotBlank() &&
            !secret.contains("YOUR_", ignoreCase = true)
    }

    override suspend fun sendRegistrationAlert(payload: RegistrationEmailPayload): RegistrationDispatchResult =
        withContext(Dispatchers.IO) {
            val endpointUrl = endpointUrlProvider()
            val secretToken = secretTokenProvider()

            if (!endpointUrl.startsWith("https://") || endpointUrl.contains("YOUR_", ignoreCase = true)) {
                return@withContext RegistrationDispatchResult(
                    isSent = false,
                    status = RegistrationEmailConstants.STATUS_FAILED,
                    message = "Google Apps Script Web App URL not configured in AI Studio Secrets."
                )
            }
            if (secretToken.isBlank() || secretToken.contains("YOUR_", ignoreCase = true)) {
                return@withContext RegistrationDispatchResult(
                    isSent = false,
                    status = RegistrationEmailConstants.STATUS_FAILED,
                    message = "Apps Script webhook secret not configured in AI Studio Secrets."
                )
            }

            try {
                val requestBody = payload.toJsonString(secretToken)
                val (httpCode, responseBody) = postFollowingAppsScriptRedirects(endpointUrl, requestBody)
                if (httpCode !in 200..299) {
                    return@withContext RegistrationDispatchResult(
                        isSent = false,
                        status = RegistrationEmailConstants.STATUS_FAILED,
                        message = "Apps Script returned HTTP $httpCode."
                    )
                }

                val parsed = runCatching { JSONObject(responseBody) }.getOrNull()
                val ok = parsed?.optBoolean("ok", false) ?: false
                val remoteStatus = parsed?.optString("status", "").orEmpty()
                val duplicate = parsed?.optBoolean("duplicate", false) ?: false
                val remoteMessage = parsed?.optString("message", "").orEmpty()

                if (ok && remoteStatus.equals(RegistrationEmailConstants.STATUS_SENT, ignoreCase = true)) {
                    RegistrationDispatchResult(
                        isSent = true,
                        status = RegistrationEmailConstants.STATUS_SENT,
                        message = remoteMessage.ifBlank {
                            "Email delivered to ${payload.recipientEmail}"
                        },
                        duplicateSuppressed = duplicate,
                        sentAtMillis = System.currentTimeMillis()
                    )
                } else {
                    RegistrationDispatchResult(
                        isSent = false,
                        status = RegistrationEmailConstants.STATUS_FAILED,
                        message = remoteMessage.ifBlank {
                            "Apps Script did not confirm email delivery."
                        }
                    )
                }
            } catch (e: Exception) {
                RegistrationDispatchResult(
                    isSent = false,
                    status = RegistrationEmailConstants.STATUS_FAILED,
                    message = e.message?.take(140)?.ifBlank { null }
                        ?: "Network error calling Google Apps Script."
                )
            }
        }

    private fun postFollowingAppsScriptRedirects(initialUrl: String, jsonBody: String): Pair<Int, String> {
        var currentUrl = initialUrl
        var method = "POST"

        for (hop in 0 until 5) {
            val connection = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                requestMethod = method
                setRequestProperty("Accept", "application/json")
                if (method == "POST") {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                }
            }

            try {
                if (method == "POST") {
                    OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                        writer.write(jsonBody)
                        writer.flush()
                    }
                }
                val code = connection.responseCode
                if (code in listOf(301, 302, 303, 307, 308)) {
                    val location = connection.getHeaderField("Location").orEmpty()
                    if (location.isBlank() || hop == 4) {
                        return code to readStreamText(connection)
                    }
                    currentUrl = location
                    if (code == 301 || code == 302 || code == 303) {
                        method = "GET"
                    }
                    continue
                }
                return code to readStreamText(connection)
            } finally {
                connection.disconnect()
            }
        }
        return 500 to "{\"ok\":false,\"status\":\"FAILED\",\"message\":\"Too many redirects\"}"
    }

    private fun readStreamText(connection: HttpURLConnection): String {
        val stream = runCatching { connection.inputStream }.getOrNull()
            ?: runCatching { connection.errorStream }.getOrNull()
            ?: return ""
        return BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
    }
}
