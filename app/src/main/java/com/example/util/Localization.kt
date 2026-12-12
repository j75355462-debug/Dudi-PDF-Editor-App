package com.example.util

enum class AppLanguage(val displayName: String, val code: String) {
    EN("English", "en"),
    HI("हिंदी (Hindi)", "hi"),
    RU("Русский (Russian)", "ru"),
    ES("Español (Spanish)", "es"),
    FR("Français (French)", "fr")
}

object Localization {
    fun t(lang: AppLanguage, en: String, hi: String, ru: String, es: String = en, fr: String = frTranslationFallback(en)): String {
        return when (lang) {
            AppLanguage.EN -> en
            AppLanguage.HI -> hi
            AppLanguage.RU -> ru
            AppLanguage.ES -> es
            AppLanguage.FR -> fr
        }
    }

    private fun frTranslationFallback(en: String): String {
        // Safe standard French terms commonly used
        return when (en) {
            "Home" -> "Accueil"
            "Scanner" -> "Scanner"
            "Vault" -> "Coffre-fort"
            "Settings" -> "Paramètres"
            else -> en
        }
    }
}
