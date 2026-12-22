package com.example.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.models.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tvmega_prefs")

data class AppPreferencesState(
    val onboardingCompleted: Boolean = false,
    val profileCreated: Boolean = false,
    val languageCode: String = "en",
    val profile: UserProfile? = null,
)

/**
 * Manages onboarding completion, localization preference, and UUID profile ownership credentials.
 * Generates a cryptographically strong ownership secret token alongside the UUID profile ID so
 * Supabase RLS/Edge Functions can verify ownership instead of trusting bare UUIDs alone.
 */
class PreferencesManager(private val context: Context) {
    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val PROFILE_CREATED = booleanPreferencesKey("profile_created")
        val PROFILE_ID = stringPreferencesKey("profile_id")
        val OWNER_TOKEN = stringPreferencesKey("owner_token")
        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val PROFILE_USERNAME = stringPreferencesKey("profile_username")
        val AVATAR_INDEX = intPreferencesKey("avatar_index")
        val AVATAR_URL = stringPreferencesKey("avatar_url")
        val LANGUAGE = stringPreferencesKey("language_code")
    }

    val state: Flow<AppPreferencesState> = context.dataStore.data.map { prefs ->
        val profileId = prefs[Keys.PROFILE_ID]
        val ownerToken = prefs[Keys.OWNER_TOKEN]
        val name = prefs[Keys.PROFILE_NAME].orEmpty()
        val username = prefs[Keys.PROFILE_USERNAME].orEmpty()
        val profile = if (!profileId.isNullOrBlank() && !ownerToken.isNullOrBlank()) {
            UserProfile(
                profileId = profileId,
                ownerToken = ownerToken,
                name = name,
                username = username,
                avatarIndex = prefs[Keys.AVATAR_INDEX] ?: 0,
                avatarUrl = prefs[Keys.AVATAR_URL],
            )
        } else null

        AppPreferencesState(
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            profileCreated = prefs[Keys.PROFILE_CREATED] ?: false,
            languageCode = prefs[Keys.LANGUAGE] ?: "en",
            profile = profile,
        )
    }

    suspend fun getSnapshot(): AppPreferencesState = state.first()

    suspend fun setLanguage(code: String) {
        val normalized = if (code in listOf("en", "fr", "ar")) code else "en"
        context.dataStore.edit { it[Keys.LANGUAGE] = normalized }
    }

    suspend fun completeOnboarding() {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = true }
    }

    suspend fun createOrUpdateProfile(
        name: String,
        username: String,
        avatarIndex: Int,
        avatarUrl: String? = null,
    ): UserProfile {
        val current = getSnapshot().profile
        val profileId = current?.profileId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
        val ownerToken = current?.ownerToken?.takeIf { it.isNotBlank() } ?: generateOwnerToken()
        val saved = UserProfile(
            profileId = profileId,
            ownerToken = ownerToken,
            name = name.trim(),
            username = username.trim().ifBlank {
                name.trim().lowercase().replace(Regex("[^a-z0-9_]+"), "_").take(20)
            },
            avatarIndex = avatarIndex,
            avatarUrl = avatarUrl,
        )
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = true
            prefs[Keys.PROFILE_CREATED] = true
            prefs[Keys.PROFILE_ID] = saved.profileId
            prefs[Keys.OWNER_TOKEN] = saved.ownerToken
            prefs[Keys.PROFILE_NAME] = saved.name
            prefs[Keys.PROFILE_USERNAME] = saved.username
            prefs[Keys.AVATAR_INDEX] = saved.avatarIndex
            if (saved.avatarUrl != null) prefs[Keys.AVATAR_URL] = saved.avatarUrl
            else prefs.remove(Keys.AVATAR_URL)
        }
        return saved
    }

    companion object {
        private fun generateOwnerToken(): String {
            val bytes = ByteArray(32)
            SecureRandom().nextBytes(bytes)
            return bytes.joinToString("") { "%02x".format(it) }
        }

        fun sha256Hex(raw: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { "%02x".format(it) }
        }
    }
}
