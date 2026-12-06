/*
 * Copyright (c) 2026 Starbright Lab.
 *
 * This source code is licensed under the MIT license found in the
 * LICENSE file in the root directory of this source tree.
 */

package com.immortal.launcher

import android.content.Context
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persisted "web app" tiles — a saved site that launches full-screen in [WebAppActivity], so a
 * dashboard (Home Assistant, Teams, B-Logicx, …) behaves like an installed app on the home grid.
 *
 * This is Immortal's answer to "Save site as app": the device has no Google Play Services, so a
 * browser can't mint a real PWA/WebAPK, and the launcher only shows real launcher activities — so
 * we model web apps as first-class home tiles of our own instead.
 */
object WebAppStore {

  private const val PREFS = "immortal_web_apps"
  private const val KEY = "web_apps"

  data class WebApp(
      val id: String,
      val title: String,
      val url: String,
      val color: Long,
  ) {
    /** Grid key: "webapp:<id>" (see WEBAPP_KEY in HomeActivity). */
    val initial: String
      get() = title.trim().firstOrNull()?.uppercase() ?: "•"
  }

  // A small, pleasant palette; a new web app is assigned one deterministically from its URL so the
  // same site always gets the same colour.
  private val PALETTE =
      longArrayOf(
          0xFF0A84FF, // blue
          0xFF30D158, // green
          0xFFFF9F0A, // orange
          0xFFFF375F, // pink/red
          0xFFBF5AF2, // purple
          0xFF64D2FF, // cyan
          0xFFFFD60A, // yellow
          0xFF5E5CE6, // indigo
      )

  fun load(context: Context): List<WebApp> {
    val raw =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
            ?: return emptyList()
    return deserialize(raw)
  }

  fun save(context: Context, apps: List<WebApp>) {
    context
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY, serialize(apps))
        .apply()
  }

  fun create(title: String, url: String): WebApp {
    val cleanUrl = normalizeUrl(url)
    val cleanTitle = title.trim().ifEmpty { hostOf(cleanUrl) }
    return WebApp(
        id = UUID.randomUUID().toString(),
        title = cleanTitle,
        url = cleanUrl,
        color = PALETTE[(cleanUrl.hashCode().let { if (it == Int.MIN_VALUE) 0 else it } and 0x7fffffff) % PALETTE.size],
    )
  }

  fun withAdded(apps: List<WebApp>, app: WebApp): List<WebApp> =
      (apps.filterNot { it.id == app.id } + app).distinctBy { it.id }

  fun without(apps: List<WebApp>, id: String): List<WebApp> = apps.filterNot { it.id == id }

  /** Prepend https:// when the user omits a scheme; trim stray whitespace. */
  fun normalizeUrl(raw: String): String {
    val t = raw.trim()
    if (t.isEmpty()) return t
    return if (t.contains("://")) t else "https://$t"
  }

  private fun hostOf(url: String): String =
      runCatching { android.net.Uri.parse(url).host?.removePrefix("www.") }.getOrNull()
          ?.takeIf { it.isNotBlank() } ?: "Web app"

  internal fun serialize(apps: List<WebApp>): String {
    val arr = JSONArray()
    apps.forEach { a ->
      arr.put(
          JSONObject()
              .put("id", a.id)
              .put("title", a.title)
              .put("url", a.url)
              .put("color", a.color))
    }
    return arr.toString()
  }

  internal fun deserialize(raw: String): List<WebApp> =
      runCatching {
            val arr = JSONArray(raw)
            buildList {
                  for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val url = obj.optString("url")
                    if (id.isBlank() || url.isBlank()) continue
                    add(
                        WebApp(
                            id = id,
                            title = obj.optString("title").ifBlank { hostOf(url) },
                            url = url,
                            color = obj.optLong("color", PALETTE[0]),
                        ))
                  }
                }
                .distinctBy { it.id }
          }
          .getOrDefault(emptyList())
}
