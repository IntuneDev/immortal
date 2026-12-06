/*
 * Copyright (c) 2026 Starbright Lab.
 *
 * This source code is licensed under the MIT license found in the
 * LICENSE file in the root directory of this source tree.
 */

package com.immortal.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.immortal.launcher.ui.theme.SampleAppTheme

/**
 * Add a web app to the home grid: a name + URL that becomes a tile launching full-screen in
 * [WebAppActivity]. Opened from the "+ Web app" button in the launcher's Manage mode.
 */
class WebAppEntryActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContent {
      SampleAppTheme(darkTheme = true) {
        WebAppEntryScreen(
            onSave = { title, url ->
              val app = WebAppStore.create(title, url)
              WebAppStore.save(this, WebAppStore.withAdded(WebAppStore.load(this), app))
              finish()
            },
            onCancel = { finish() },
        )
      }
    }
  }
}

@Composable
private fun WebAppEntryScreen(onSave: (String, String) -> Unit, onCancel: () -> Unit) {
  var title by remember { mutableStateOf("") }
  var url by remember { mutableStateOf("") }
  val (_, initialFocus) = rememberInitialFocus()

  val trimmedUrl = url.trim()
  // Accept a bare host too (we prepend https:// on save); require at least a dotted domain.
  val valid =
      trimmedUrl.startsWith("http://", true) ||
          trimmedUrl.startsWith("https://", true) ||
          (trimmedUrl.contains(".") && !trimmedUrl.contains(" "))

  BackHandler { onCancel() }

  Column(
      modifier =
          Modifier.fillMaxSize()
              .background(Color(0xFF101012))
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 28.dp, vertical = 32.dp),
  ) {
    Column(modifier = Modifier.widthIn(max = 1100.dp)) {
      Text("Add web app", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.SemiBold)
      Text(
          "Save any site as a home-screen app. It gets its own tile and opens full-screen with no " +
              "address bar — great for Home Assistant, Teams, or a B-Logicx dashboard. Press Back " +
              "to leave the web app.",
          color = Color(0xFF9A9A9A),
          fontSize = 16.sp,
          modifier = Modifier.padding(top = 6.dp),
      )

      Spacer(Modifier.heightIn(min = 22.dp))

      Text("Name", color = Color(0xFFBBBBBB), fontSize = 14.sp, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
      OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          placeholder = { Text("Teams", color = Color(0xFF777777)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
          shape = RoundedCornerShape(14.dp),
      )

      Spacer(Modifier.heightIn(min = 18.dp))

      Text("Address", color = Color(0xFFBBBBBB), fontSize = 14.sp, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
      OutlinedTextField(
          value = url,
          onValueChange = { url = it },
          placeholder = { Text("teams.microsoft.com", color = Color(0xFF777777)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
          shape = RoundedCornerShape(14.dp),
      )
      Text(
          when {
            trimmedUrl.isEmpty() -> "Enter a web address, e.g. teams.microsoft.com."
            valid -> "Looks good. https:// is added automatically if you leave it off."
            else -> "That doesn't look like a web address."
          },
          color = if (valid || trimmedUrl.isEmpty()) Color(0xFF9A9A9A) else Color(0xFFE89090),
          fontSize = 13.sp,
          modifier = Modifier.padding(top = 10.dp, start = 4.dp),
      )

      Spacer(Modifier.heightIn(min = 26.dp))
      Surface(
          color = if (valid) Color(0xFF2E6BE6) else Color(0xFF2A2A2C),
          shape = RoundedCornerShape(16.dp),
          modifier =
              Modifier.fillMaxWidth().then(initialFocus).tvFocusable(
                  RoundedCornerShape(16.dp), focusScale = 1f) {
                if (valid) onSave(title, trimmedUrl)
              },
      ) {
        Text(
            "Add to home",
            color = if (valid) Color.White else Color(0xFF777777),
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 16.dp).fillMaxWidth(),
        )
      }
      Spacer(Modifier.heightIn(min = 12.dp))
      Surface(
          color = Color(0xFF1C1C1E),
          shape = RoundedCornerShape(16.dp),
          modifier =
              Modifier.fillMaxWidth().tvFocusable(RoundedCornerShape(16.dp), focusScale = 1f) {
                onCancel()
              },
      ) {
        Text(
            "Cancel",
            color = Color(0xFFDDDDDD),
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 14.dp).fillMaxWidth(),
        )
      }
    }
  }
}
