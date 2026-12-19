package com.example.carenest.data

/** One health article shown in the app. */
data class HealthArticle(val title: String, val summary: String)

/**
 * Gets health articles from the API. The API is passed in the constructor,
 * so a test can give it a fake API instead of the real network.
 */
class HealthRepository(private val api: HealthApi = ApiClient.api) {

    /** Throws an exception if the network or the server fails. */
    suspend fun getArticles(): List<HealthArticle> =
        api.getGlucoseArticles().feed.entry.map { entry ->
            HealthArticle(title = entry.title.value, summary = entry.summary.value)
        }
}
