package com.atakandalkiran.androidcountriesapp.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun listsSurviveARoundTrip() {
        listOf(emptyList(), listOf("a"), listOf("Côte d'Ivoire", "a,\"b\"", "日本")).forEach {
            assertEquals(it, converters.toCountryLangList(converters.fromCountryLangList(it)))
        }
    }

    @Test
    fun nullStaysNull() {
        assertNull(converters.fromCountryLangList(null))
        assertNull(converters.toCountryLangList(null))
    }
}
