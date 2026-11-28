package com.example.carenest.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/** Parsing and formatting of decimal measurement values. */
object MeasurementFormat {

    private const val MAX_INPUT_LENGTH = 6

    /**
     * Keeps only digits and a single decimal separator. Both "." and "," are
     * accepted because many European keyboards use a comma.
     */
    fun sanitizeInput(raw: String): String {
        val sb = StringBuilder()
        var hasSeparator = false
        for (c in raw) {
            when {
                c.isDigit() -> sb.append(c)
                (c == '.' || c == ',') && !hasSeparator -> {
                    sb.append(c)
                    hasSeparator = true
                }
            }
            if (sb.length >= MAX_INPUT_LENGTH) break
        }
        return sb.toString()
    }

    /** Parses user input, returning null when the text is not a valid number. */
    fun parse(input: String): Double? =
        input.trim().replace(',', '.').toDoubleOrNull()

    /** Formats a value for display using the device locale, e.g. "5.2" or "5,2". */
    fun format(value: Double, locale: Locale = Locale.getDefault()): String =
        DecimalFormat("0.0#", DecimalFormatSymbols.getInstance(locale)).format(value)
}
