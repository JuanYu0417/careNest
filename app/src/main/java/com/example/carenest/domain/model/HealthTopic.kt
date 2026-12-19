package com.example.carenest.domain.model

/**
 * A health information article about a blood test, retrieved from MedlinePlus.
 *
 * @property summaryHtml short article text as simple HTML (headings, paragraphs, links).
 * @property url link to the full article on the MedlinePlus website, or null if missing.
 */
data class HealthTopic(
    val title: String,
    val summaryHtml: String,
    val url: String?,
)

/** Why health information could not be loaded. */
enum class HealthInfoError {
    /** The device is offline or the server could not be reached. */
    NO_CONNECTION,

    /** The server answered with an error (e.g. HTTP 500). */
    SERVER_ERROR,

    /** Anything else, e.g. a response that could not be read. */
    UNEXPECTED,
}

/** Outcome of a health information request. */
sealed interface HealthInfoResult {
    data class Success(val topics: List<HealthTopic>) : HealthInfoResult
    data class Failure(val error: HealthInfoError) : HealthInfoResult
}
