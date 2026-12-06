/*
 * Copyright (c) 2026 Starbright Lab.
 *
 * This source code is licensed under the MIT license found in the
 * LICENSE file in the root directory of this source tree.
 */

package com.immortal.launcher

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Full-screen, chrome-less WebView that renders a saved [WebAppStore.WebApp] like a standalone app.
 * Launched from a home web-app tile. Keeps the screen on (it's a wall dashboard) and stays
 * immersive; Back navigates the page's own history, then exits.
 */
class WebAppActivity : ComponentActivity() {

  companion object {
    const val EXTRA_URL = "com.immortal.launcher.extra.URL"
    const val EXTRA_TITLE = "com.immortal.launcher.extra.TITLE"
  }

  private var webView: WebView? = null

  @SuppressLint("SetJavaScriptEnabled")
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val url = intent.getStringExtra(EXTRA_URL)?.takeIf { it.isNotBlank() }
    if (url == null) {
      finish()
      return
    }

    WindowCompat.setDecorFitsSystemWindows(window, false)
    // Keep the dashboard awake while its web app is on screen.
    window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

    val view =
        WebView(this).apply {
          layoutParams =
              ViewGroup.LayoutParams(
                  ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
          setBackgroundColor(Color.BLACK)
          with(settings) {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
            mediaPlaybackRequiresUserGesture = false
            cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(false)
          }
          // Keep every navigation inside this web app rather than kicking out to a browser.
          webViewClient = WebViewClient()
          webChromeClient = WebChromeClient()
        }
    webView = view
    setContentView(view)
    view.loadUrl(url)

    applyImmersive()
  }

  override fun onResume() {
    super.onResume()
    webView?.onResume()
    applyImmersive()
  }

  override fun onPause() {
    super.onPause()
    webView?.onPause()
  }

  override fun onWindowFocusChanged(hasFocus: Boolean) {
    super.onWindowFocusChanged(hasFocus)
    if (hasFocus) applyImmersive()
  }

  @Suppress("DEPRECATION")
  override fun onBackPressed() {
    val wv = webView
    if (wv != null && wv.canGoBack()) wv.goBack() else super.onBackPressed()
  }

  override fun onDestroy() {
    webView?.let { wv ->
      (wv.parent as? ViewGroup)?.removeView(wv)
      wv.stopLoading()
      wv.destroy()
    }
    webView = null
    super.onDestroy()
  }

  private fun applyImmersive() {
    val controller = WindowInsetsControllerCompat(window, window.decorView)
    controller.hide(WindowInsetsCompat.Type.systemBars())
    controller.systemBarsBehavior =
        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    window.decorView.systemUiVisibility =
        (View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
  }
}
