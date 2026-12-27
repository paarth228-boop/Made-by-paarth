package com.example.data.addons

import com.example.data.local.StremioAddonDao
import com.example.data.local.StremioAddonEntity
import com.example.model.StremioAddon
import com.example.model.StremioCatalogRef
import com.example.model.StremioMetaItem
import com.example.model.StremioStreamSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class StremioAddonRepository(
    private val addonDao: StremioAddonDao
) {
    private val json = Json { ignoreUnknownKeys = true }

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    val addonsFlow: Flow<List<StremioAddon>> = addonDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    fun normalizeManifestUrl(rawInput: String): Result<String> {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter a Stremio addon manifest URL."))
        }
        val upgraded = when {
            trimmed.startsWith("stremio://", ignoreCase = true) ->
                "https://" + trimmed.substring("stremio://".length)
            trimmed.startsWith("http://", ignoreCase = true) ->
                "https://" + trimmed.substring("http://".length)
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            else -> "https://$trimmed"
        }
        val clean = upgraded.substringBefore('#').trimEnd('/')
        val withManifest = if (clean.endsWith("/manifest.json", ignoreCase = true)) {
            clean
        } else {
            "$clean/manifest.json"
        }
        val isValidUrl = runCatching {
            val uri = java.net.URI(withManifest)
            uri.scheme == "https" && !uri.host.isNullOrBlank()
        }.getOrDefault(false)

        return if (isValidUrl) {
            Result.success(withManifest)
        } else {
            Result.failure(IllegalArgumentException("Invalid URL. Example: https://v3-cinemeta.strem.io/manifest.json"))
        }
    }

    suspend fun installOrRefreshAddon(rawUrl: String): Result<StremioAddon> = withContext(Dispatchers.IO) {
        val manifestUrl = normalizeManifestUrl(rawUrl).getOrElse { return@withContext Result.failure(it) }
        val baseUrl = manifestUrl.removeSuffix("/manifest.json")

        runCatching {
            val request = Request.Builder()
                .url(manifestUrl)
                .header("User-Agent", "CineRoam/1.0 (Android; StremioAddonClient)")
                .header("Accept", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Addon server returned HTTP ${response.code}")
                }
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) {
                    throw IllegalStateException("Addon manifest was empty.")
                }
                val root = json.parseToJsonElement(body).jsonObject

                val addonId = root.stringOrNull("id")?.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("Manifest is missing required field 'id'.")
                val name = root.stringOrNull("name")?.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("Manifest is missing required field 'name'.")
                val version = root.stringOrNull("version") ?: "1.0.0"
                val description = root.stringOrNull("description") ?: "Stremio compatible extension."
                val logoUrl = root.stringOrNull("logo")?.replaceFirst("http://", "https://")

                val types = root["types"]?.let { elem ->
                    (elem as? JsonArray)?.mapNotNull { it.jsonPrimitive.contentOrNull }
                } ?: emptyList()

                val resources = parseResources(root["resources"])
                val catalogs = parseCatalogs(root["catalogs"])

                val existing = addonDao.getByManifestUrl(manifestUrl)
                val entity = StremioAddonEntity(
                    manifestUrl = manifestUrl,
                    baseUrl = baseUrl,
                    addonId = addonId,
                    name = name,
                    version = version,
                    description = description,
                    logoUrl = logoUrl,
                    typesCsv = types.joinToString(","),
                    resourcesCsv = resources.joinToString(","),
                    catalogsJson = json.encodeToString(catalogs),
                    isEnabled = existing?.isEnabled ?: true,
                    installedAtMs = existing?.installedAtMs ?: System.currentTimeMillis()
                )
                addonDao.upsert(entity)
                entity.toDomain()
            }
        }
    }

    suspend fun setAddonEnabled(manifestUrl: String, enabled: Boolean) {
        addonDao.setEnabled(manifestUrl, enabled)
    }

    suspend fun removeAddon(manifestUrl: String) {
        addonDao.deleteByManifestUrl(manifestUrl)
    }

    suspend fun fetchCatalog(
        addon: StremioAddon,
        catalog: StremioCatalogRef,
        searchQuery: String = ""
    ): Result<List<StremioMetaItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val encodedQuery = searchQuery.trim().takeIf { it.isNotEmpty() }?.let {
                URLEncoder.encode(it, "UTF-8").replace("+", "%20")
            }
            val url = if (encodedQuery != null) {
                "${addon.baseUrl}/catalog/${catalog.type}/${catalog.id}/search=$encodedQuery.json"
            } else {
                "${addon.baseUrl}/catalog/${catalog.type}/${catalog.id}.json"
            }

            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "CineRoam/1.0 (Android; StremioAddonClient)")
                .header("Accept", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Catalog returned HTTP ${response.code}")
                }
                val body = response.body?.string().orEmpty()
                val root = json.parseToJsonElement(body).jsonObject
                val metas = root["metas"] as? JsonArray ?: JsonArray(emptyList())

                metas.mapNotNull { elem ->
                    val obj = elem as? JsonObject ?: return@mapNotNull null
                    val id = obj.stringOrNull("id") ?: obj.stringOrNull("imdb_id") ?: return@mapNotNull null
                    val name = obj.stringOrNull("name") ?: return@mapNotNull null
                    val genres = (obj["genre"] as? JsonArray)
                        ?.mapNotNull { it.jsonPrimitive.contentOrNull }
                        ?: emptyList()
                    StremioMetaItem(
                        id = id,
                        type = obj.stringOrNull("type") ?: catalog.type,
                        name = name,
                        posterUrl = obj.stringOrNull("poster")?.replaceFirst("http://", "https://"),
                        description = obj.stringOrNull("description"),
                        releaseInfo = obj.stringOrNull("releaseInfo") ?: obj.stringOrNull("released")?.take(4),
                        imdbRating = obj.stringOrNull("imdbRating"),
                        genres = genres,
                        addonName = addon.name
                    )
                }
            }
        }
    }

    suspend fun fetchStreamsFromEnabledAddons(
        type: String,
        itemId: String
    ): List<StremioStreamSource> = withContext(Dispatchers.IO) {
        val streamAddons = addonDao.getAllOnce()
            .map { it.toDomain() }
            .filter { it.isEnabled && it.supportsStreams }

        val results = mutableListOf<StremioStreamSource>()
        for (addon in streamAddons) {
            runCatching {
                val url = "${addon.baseUrl}/stream/$type/$itemId.json"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "CineRoam/1.0 (Android; StremioAddonClient)")
                    .header("Accept", "application/json")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use
                    val body = response.body?.string().orEmpty()
                    val root = json.parseToJsonElement(body).jsonObject
                    val streams = root["streams"] as? JsonArray ?: return@use
                    streams.forEach { elem ->
                        val obj = elem as? JsonObject ?: return@forEach
                        val streamUrl = obj.stringOrNull("url")?.takeIf { it.startsWith("http") }
                        val externalUrl = obj.stringOrNull("externalUrl")?.takeIf { it.startsWith("http") }
                        if (streamUrl != null || externalUrl != null) {
                            results.add(
                                StremioStreamSource(
                                    name = obj.stringOrNull("name") ?: addon.name,
                                    title = obj.stringOrNull("title")
                                        ?: obj.stringOrNull("description")
                                        ?: "Available stream",
                                    url = streamUrl,
                                    externalUrl = externalUrl,
                                    addonName = addon.name
                                )
                            )
                        }
                    }
                }
            }
        }
        results
    }

    private fun parseResources(elem: kotlinx.serialization.json.JsonElement?): List<String> {
        val arr = elem as? JsonArray ?: return emptyList()
        return arr.mapNotNull { item ->
            when (item) {
                is JsonPrimitive -> item.contentOrNull
                is JsonObject -> item.stringOrNull("name")
                else -> null
            }
        }.distinct()
    }

    private fun parseCatalogs(elem: kotlinx.serialization.json.JsonElement?): List<StremioCatalogRef> {
        val arr = elem as? JsonArray ?: return emptyList()
        return arr.mapNotNull { item ->
            val obj = item as? JsonObject ?: return@mapNotNull null
            val type = obj.stringOrNull("type") ?: return@mapNotNull null
            val id = obj.stringOrNull("id") ?: return@mapNotNull null
            val name = obj.stringOrNull("name")?.takeIf { it.isNotBlank() }
                ?: "${id.replaceFirstChar { it.uppercase() }} (${type.replaceFirstChar { it.uppercase() }})"
            StremioCatalogRef(type = type, id = id, name = name)
        }.take(12)
    }

    private fun JsonObject.stringOrNull(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull

    private fun StremioAddonEntity.toDomain(): StremioAddon {
        val parsedCatalogs = runCatching {
            json.decodeFromString<List<StremioCatalogRef>>(catalogsJson)
        }.getOrDefault(emptyList())
        return StremioAddon(
            manifestUrl = manifestUrl,
            baseUrl = baseUrl,
            id = addonId,
            name = name,
            version = version,
            description = description,
            logoUrl = logoUrl,
            types = typesCsv.split(',').filter { it.isNotBlank() },
            resources = resourcesCsv.split(',').filter { it.isNotBlank() },
            catalogs = parsedCatalogs,
            isEnabled = isEnabled,
            installedAtMs = installedAtMs
        )
    }
}
