package hackathon.plozdev.repository

import android.content.Context

/**
 * Class quản lý share preferences cho ngôn ngữ
 */
class LanguagePreference(context: Context) {
    private val sharedPreferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    fun saveLanguage(languageCode: String) {
        sharedPreferences.edit().putString("language_code", languageCode).apply()
    }

    fun getLanguage(): String? {
        return sharedPreferences.getString("language_code", null)
    }
}