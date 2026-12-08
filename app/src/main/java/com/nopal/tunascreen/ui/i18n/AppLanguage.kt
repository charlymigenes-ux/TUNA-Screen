package com.nopal.tunascreen.ui.i18n

/** Idiomas soportados por la app. El orden de declaración define el orden de
 *  aparición en el selector de Ajustes. */
enum class AppLanguage(val storageValue: String, val displayName: String) {
    ES("es", "Español"),
    EN("en", "English"),
    PT("pt", "Português");

    companion object {
        fun fromStorage(value: String?): AppLanguage =
            entries.firstOrNull { it.storageValue == value } ?: ES
    }
}
