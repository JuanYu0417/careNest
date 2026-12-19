package com.example.carenest.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/*
 * DTOs for the MedlinePlus Connect JSON response. Only the fields the app uses
 * are declared; everything else is ignored. Shape (simplified):
 *
 * { "feed": { "entry": [ {
 *     "title":   { "_value": "Cholesterol" },
 *     "summary": { "_value": "<p>…</p>" },
 *     "link":    [ { "href": "https://medlineplus.gov/…" } ]
 * } ] } }
 */

@Serializable
data class MedlinePlusResponse(
    val feed: FeedDto = FeedDto(),
)

@Serializable
data class FeedDto(
    val entry: List<EntryDto> = emptyList(),
)

@Serializable
data class EntryDto(
    val title: TextValueDto? = null,
    val summary: TextValueDto? = null,
    val link: List<LinkDto> = emptyList(),
)

@Serializable
data class TextValueDto(
    @SerialName("_value") val value: String = "",
)

@Serializable
data class LinkDto(
    val href: String = "",
)

/** JSON configuration used for MedlinePlus responses. */
val MedlinePlusJson = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
}
