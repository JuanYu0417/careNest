package com.example.carenest.data

import org.junit.Assert.assertEquals
import org.junit.Test

class GlucoseCheckTest {

    @Test
    fun lowValue() = assertEquals(GlucoseStatus.LOW, checkGlucose(3.5))

    @Test
    fun normalValues() {
        assertEquals(GlucoseStatus.NORMAL, checkGlucose(3.9))
        assertEquals(GlucoseStatus.NORMAL, checkGlucose(5.5))
    }

    @Test
    fun highValue() = assertEquals(GlucoseStatus.HIGH, checkGlucose(6.1))
}
