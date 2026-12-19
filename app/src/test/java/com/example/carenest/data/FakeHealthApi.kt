package com.example.carenest.data

import java.io.IOException

/** Test replacement for the real API: returns the given titles, or fails like a lost connection. */
class FakeHealthApi(
    private val titles: List<String> = emptyList(),
    private val fail: Boolean = false,
) : HealthApi {

    override suspend fun getGlucoseArticles(): HealthResponse {
        if (fail) throw IOException("No connection")
        val entries = titles.map { title ->
            HealthResponse.Entry(HealthResponse.Text(title), HealthResponse.Text("Summary of $title"))
        }
        return HealthResponse(HealthResponse.Feed(entries))
    }
}
