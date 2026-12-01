package com.example.nature.ui.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormattersTest {

    @Test
    fun formatCount_groupsThousands() {
        // Розділювач — пробіл (звичайний чи нерозривний залежно від JDK), тож порівнюємо без нього.
        val formatted = formatCount(493_717)
        assertEquals("493717", formatted.filter { it.isDigit() })
        assertEquals(7, formatted.length)
        assertEquals("86", formatCount(86))
    }

    @Test
    fun shortPlace_dropsPostalCodeAndCountry() {
        assertEquals(
            "вул. Маршала Гречка, Київ",
            shortPlace("вул. Маршала Гречка, Київ, Україна, 02000")
        )
        assertEquals("20В, Київ", shortPlace("20В, Київ, Україна, 02000"))
        assertEquals("Kyiv", shortPlace("Kyiv, Ukraine"))
    }

    @Test
    fun shortPlace_keepsOriginalWhenNothingElseLeft() {
        assertEquals("Україна", shortPlace("Україна"))
        assertNull(shortPlace("  "))
        assertNull(shortPlace(null))
    }
}
