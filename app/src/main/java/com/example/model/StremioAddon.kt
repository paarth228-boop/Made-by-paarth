package com.example.model

import kotlinx.serialization.Serializable

@Serializable
data class StremioCatalogRef(
    val type: String,
    val id: String,
    val name: String = id
)

data class StremioAddon(
    val manifestUrl: String,
    val baseUrl: String,
    val id: String,
    val name: String,
    val version: String,
    val description: String,
    val logoUrl: String? = null,
    val types: List<String> = emptyList(),
    val resources: List<String> = emptyList(),
    val catalogs: List<StremioCatalogRef> = emptyList(),
    val isEnabled: Boolean = true,
    val installedAtMs: Long = 0L
) {
    val hasCatalogs: Boolean get() = catalogs.isNotEmpty()
    val supportsStreams: Boolean get() = resources.any { it.equals("stream", ignoreCase = true) }
    val supportsSubtitles: Boolean get() = resources.any { it.equals("subtitles", ignoreCase = true) }
}

data class StremioMetaItem(
    val id: String,
    val type: String,
    val name: String,
    val posterUrl: String? = null,
    val description: String? = null,
    val releaseInfo: String? = null,
    val imdbRating: String? = null,
    val genres: List<String> = emptyList(),
    val addonName: String
)

data class StremioStreamSource(
    val name: String,
    val title: String,
    val url: String? = null,
    val externalUrl: String? = null,
    val addonName: String
) {
    val isDirectPlayable: Boolean get() = !url.isNullOrBlank()
}

data class AddonPreset(
    val name: String,
    val manifestUrl: String,
    val category: String,
    val description: String
)

object StremioPresets {
    // All preset manifest URLs verified live HTTP 200 JSON manifests
    val official: List<AddonPreset> = listOf(
        AddonPreset(
            name = "Cinemeta",
            manifestUrl = "https://v3-cinemeta.strem.io/manifest.json",
            category = "Catalog & Meta",
            description = "Official Stremio catalog for trending movies and series."
        ),
        AddonPreset(
            name = "OpenSubtitles v3",
            manifestUrl = "https://opensubtitles-v3.strem.io/manifest.json",
            category = "Subtitles",
            description = "Multi-language subtitle lookup for movies and shows."
        ),
        AddonPreset(
            name = "WatchHub",
            manifestUrl = "https://watchhub.strem.io/manifest.json",
            category = "Streams",
            description = "Checks where titles are available to stream across services."
        )
    )
}
