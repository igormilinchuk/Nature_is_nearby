package com.example.nature.ui.common

import java.text.NumberFormat
import java.util.Locale

private val UkrainianLocale: Locale = Locale.forLanguageTag("uk-UA")

/** 493717 → «493 717»: розряди через нерозривний пробіл, як прийнято в українській. */
fun formatCount(value: Int): String =
    NumberFormat.getIntegerInstance(UkrainianLocale).format(value)

private val PostalCode = Regex("""\d{4,6}""")
private val CountryNames = setOf("україна", "ukraine")

/**
 * Коротке місце для картки: без поштового індексу й назви країни.
 * «вул. Маршала Гречка, Київ, Україна, 02000» → «вул. Маршала Гречка, Київ».
 * Повна адреса лишається на екрані деталей.
 */
fun shortPlace(place: String?): String? {
    if (place.isNullOrBlank()) return null
    val parts = place.split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
    val meaningful = parts.filterNot { part ->
        PostalCode.matches(part) || part.lowercase() in CountryNames
    }
    return meaningful.ifEmpty { parts }.joinToString(", ")
}
