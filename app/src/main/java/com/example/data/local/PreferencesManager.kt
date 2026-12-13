package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "scholarhub_prefs")

data class AppPreferences(
    val loggedInUserId: String? = null,
    val sessionToken: String? = null,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val isDarkMode: Boolean = false,
    val allowStudentUploads: Boolean = true,
    val defaultLanguage: AppLanguage = AppLanguage.ENGLISH,
    val notifyStudyUpdates: Boolean = true,
    val notifyTestReminders: Boolean = true,
    val notifyUploadApprovals: Boolean = true,
    val privateUploadsByDefault: Boolean = true,
    val allowPdfDownloads: Boolean = false
)

interface AppPreferencesStore {
    val preferencesFlow: Flow<AppPreferences>
    suspend fun setLoggedInUserId(userId: String?)
    suspend fun setAuthSession(userId: String?, sessionToken: String?)
    suspend fun setLanguage(language: AppLanguage)
    suspend fun setDarkMode(enabled: Boolean)
    suspend fun updatePlatformSettings(allowStudentUploads: Boolean, defaultLanguage: AppLanguage)
    suspend fun updateNotificationPreferences(studyUpdates: Boolean, testReminders: Boolean, uploadApprovals: Boolean)
    suspend fun setPrivateUploadsByDefault(privateDefault: Boolean)
    suspend fun setAllowPdfDownloads(allowed: Boolean) {}
}

class PreferencesManager(private val context: Context) : AppPreferencesStore {
    private object Keys {
        val LOGGED_IN_USER_ID = stringPreferencesKey("logged_in_user_id")
        val SESSION_TOKEN = stringPreferencesKey("session_token")
        val LANGUAGE = stringPreferencesKey("app_language")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val ALLOW_STUDENT_UPLOADS = booleanPreferencesKey("allow_student_uploads")
        val DEFAULT_LANGUAGE = stringPreferencesKey("default_language")
        val NOTIFY_STUDY_UPDATES = booleanPreferencesKey("notify_study_updates")
        val NOTIFY_TEST_REMINDERS = booleanPreferencesKey("notify_test_reminders")
        val NOTIFY_UPLOAD_APPROVALS = booleanPreferencesKey("notify_upload_approvals")
        val UPLOAD_DEFAULT_PRIVATE = booleanPreferencesKey("private_uploads_by_default")
        val ALLOW_PDF_DOWNLOADS = booleanPreferencesKey("allow_pdf_downloads")
    }

    override val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        AppPreferences(
            loggedInUserId = prefs[Keys.LOGGED_IN_USER_ID]?.takeIf { it.isNotBlank() },
            sessionToken = prefs[Keys.SESSION_TOKEN]?.takeIf { it.isNotBlank() },
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            isDarkMode = prefs[Keys.DARK_MODE] ?: false,
            allowStudentUploads = prefs[Keys.ALLOW_STUDENT_UPLOADS] ?: true,
            defaultLanguage = AppLanguage.fromCode(prefs[Keys.DEFAULT_LANGUAGE]),
            notifyStudyUpdates = prefs[Keys.NOTIFY_STUDY_UPDATES] ?: true,
            notifyTestReminders = prefs[Keys.NOTIFY_TEST_REMINDERS] ?: true,
            notifyUploadApprovals = prefs[Keys.NOTIFY_UPLOAD_APPROVALS] ?: true,
            privateUploadsByDefault = prefs[Keys.UPLOAD_DEFAULT_PRIVATE] ?: true,
            allowPdfDownloads = prefs[Keys.ALLOW_PDF_DOWNLOADS] ?: false
        )
    }

    override suspend fun setLoggedInUserId(userId: String?) {
        setAuthSession(userId, null)
    }

    override suspend fun setAuthSession(userId: String?, sessionToken: String?) {
        context.dataStore.edit { prefs ->
            if (userId.isNullOrBlank()) {
                prefs.remove(Keys.LOGGED_IN_USER_ID)
                prefs.remove(Keys.SESSION_TOKEN)
            } else {
                prefs[Keys.LOGGED_IN_USER_ID] = userId
                if (sessionToken.isNullOrBlank()) {
                    prefs.remove(Keys.SESSION_TOKEN)
                } else {
                    prefs[Keys.SESSION_TOKEN] = sessionToken
                }
            }
        }
    }

    override suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    override suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }

    override suspend fun updatePlatformSettings(allowStudentUploads: Boolean, defaultLanguage: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ALLOW_STUDENT_UPLOADS] = allowStudentUploads
            prefs[Keys.DEFAULT_LANGUAGE] = defaultLanguage.code
        }
    }

    override suspend fun updateNotificationPreferences(
        studyUpdates: Boolean,
        testReminders: Boolean,
        uploadApprovals: Boolean
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFY_STUDY_UPDATES] = studyUpdates
            prefs[Keys.NOTIFY_TEST_REMINDERS] = testReminders
            prefs[Keys.NOTIFY_UPLOAD_APPROVALS] = uploadApprovals
        }
    }

    override suspend fun setPrivateUploadsByDefault(privateDefault: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.UPLOAD_DEFAULT_PRIVATE] = privateDefault
        }
    }

    override suspend fun setAllowPdfDownloads(allowed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ALLOW_PDF_DOWNLOADS] = allowed
        }
    }
}
