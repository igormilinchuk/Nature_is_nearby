package com.example.nature.data

/** Вибір теми користувачем. SYSTEM — як у налаштуваннях телефону. */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK;

    /** Чи показувати темну схему, якщо система зараз [systemInDark]. */
    fun isDark(systemInDark: Boolean): Boolean = when (this) {
        SYSTEM -> systemInDark
        LIGHT -> false
        DARK -> true
    }

    companion object {
        /** Безпечне читання збереженого значення: невідоме чи порожнє — SYSTEM. */
        fun fromStorage(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}
