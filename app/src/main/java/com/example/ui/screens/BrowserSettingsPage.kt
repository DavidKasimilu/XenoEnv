package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Chrome (Material You green-dark) colors measured from the screenshots
private val ChromeBg = Color(0xFF272B23)
private val ChromeCard = Color(0xFF363B32)
private val ChromeText = Color(0xFFE0E4D8)
private val ChromeSubText = Color(0xFFC0CAB7)

/** Round icon button used in the top row of the Chrome style 3-dot menu. */
@Composable
fun ChromeMenuRoundIcon(
    icon: ImageVector,
    description: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(if (enabled) Color(0xFF1C2119) else Color(0xFF4A5046).copy(alpha = 0.5f))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (enabled) ChromeText else ChromeSubText.copy(alpha = 0.4f),
            modifier = Modifier.size(22.dp)
        )
    }
}

/** Chrome style Settings page: Basics, Advanced groups of rounded rows. Only real actions are listed. */
@Composable
fun ChromeSettingsPage(
    addressBarOnTop: Boolean,
    savedPasswordCount: Int,
    onToggleAddressBar: () -> Unit,
    onOpenPasswords: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenMedia: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ChromeBg)
            .statusBarsPadding()
            .testTag("chrome_settings_page")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChromeText)
            }
            Text(
                text = "Settings",
                fontSize = 24.sp,
                color = ChromeText,
                modifier = Modifier.padding(start = 12.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
        ) {
            SectionLabel("Basics")
            SettingsGroup {
                SettingsRow("Search engine", "Google", onClick = null, first = true, last = false)
                SettingsRow(
                    "Address bar",
                    if (addressBarOnTop) "Top" else "Hidden",
                    onClick = onToggleAddressBar,
                    first = false,
                    last = false
                )
                SettingsRow(
                    "Autofill and passwords",
                    if (savedPasswordCount == 1) "1 saved password" else "$savedPasswordCount saved passwords",
                    onClick = onOpenPasswords,
                    first = false,
                    last = true
                )
            }

            SectionLabel("Advanced")
            SettingsGroup {
                SettingsRow("History", "Pages you visited", onClick = onOpenHistory, first = true, last = false)
                SettingsRow("Downloads", "Files you downloaded", onClick = onOpenDownloads, first = false, last = false)
                SettingsRow("Media", "Videos and audio found on pages", onClick = onOpenMedia, first = false, last = true)
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 15.sp,
        color = ChromeSubText,
        modifier = Modifier.padding(start = 12.dp, top = 22.dp, bottom = 10.dp)
    )
}

@Composable
private fun SettingsGroup(content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) { content() }
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String?,
    onClick: (() -> Unit)?,
    first: Boolean,
    last: Boolean
) {
    val shape = RoundedCornerShape(
        topStart = if (first) 28.dp else 4.dp,
        topEnd = if (first) 28.dp else 4.dp,
        bottomStart = if (last) 28.dp else 4.dp,
        bottomEnd = if (last) 28.dp else 4.dp
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ChromeCard)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 22.dp, vertical = 20.dp)
    ) {
        Text(text = title, fontSize = 18.sp, color = ChromeText)
        if (!subtitle.isNullOrBlank()) {
            Text(text = subtitle, fontSize = 15.sp, color = ChromeSubText, modifier = Modifier.padding(top = 2.dp))
        }
    }
}
