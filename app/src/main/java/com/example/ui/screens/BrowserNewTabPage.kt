package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.BrowserHistoryItem

private data class NtpShortcut(val label: String, val url: String)

private val DEFAULT_SHORTCUTS = listOf(
    NtpShortcut("Google", "https://www.google.com"),
    NtpShortcut("YouTube", "https://m.youtube.com"),
    NtpShortcut("GitHub", "https://github.com"),
    NtpShortcut("WhatsApp", "https://web.whatsapp.com"),
    NtpShortcut("Gmail", "https://mail.google.com")
)

/**
 * Chrome style "New tab" page: Google logo, search pill, quick pills, shortcut tiles
 * (built from your most visited sites) and a saved passwords card.
 */
@Composable
fun ChromeNewTabPage(
    history: List<BrowserHistoryItem>,
    savedPasswordCount: Int,
    onSearch: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenDownloads: () -> Unit,
    onManagePasswords: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }

    val shortcuts = remember(history) {
        val fromHistory = history
            .mapNotNull { item ->
                val host = try {
                    android.net.Uri.parse(item.url).host?.removePrefix("www.")
                } catch (_: Exception) {
                    null
                }
                if (host.isNullOrBlank() || !item.url.startsWith("http")) null else host to item.url
            }
            .groupBy { it.first }
            .entries
            .sortedByDescending { it.value.size }
            .take(8)
            .map { (host, list) -> NtpShortcut(host, list.first().second) }
        val result = fromHistory.toMutableList()
        for (d in DEFAULT_SHORTCUTS) {
            if (result.size >= 8) break
            val dHost = d.url.substringAfter("://").removePrefix("www.").substringBefore("/")
            if (result.none { it.label.contains(dHost.substringBefore(".")) }) result.add(d)
        }
        result.toList()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF2F4B2C), Color(0xFF16221A), Color(0xFF101410))
                )
            )
            .testTag("browser_new_tab_page")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(64.dp))

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color(0xFF8AB4F8))) { append("G") }
                    withStyle(SpanStyle(color = Color(0xFFF28B82))) { append("o") }
                    withStyle(SpanStyle(color = Color(0xFFFDD663))) { append("o") }
                    withStyle(SpanStyle(color = Color(0xFF8AB4F8))) { append("g") }
                    withStyle(SpanStyle(color = Color(0xFF81C995))) { append("l") }
                    withStyle(SpanStyle(color = Color(0xFFF28B82))) { append("e") }
                },
                fontSize = 56.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Search pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color.White)
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search",
                    tint = Color(0xFF444746),
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { if (query.isNotBlank()) onSearch(query) }
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search Google or type URL",
                            color = Color(0xFF5F6368),
                            fontSize = 17.sp
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = Color(0xFF1F1F1F), fontSize = 17.sp),
                        cursorBrush = SolidColor(Color(0xFF1A73E8)),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = {
                            if (query.isNotBlank()) onSearch(query)
                        }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ntp_search_input")
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NtpPill(
                    icon = Icons.Filled.AutoAwesome,
                    label = "AI Mode",
                    modifier = Modifier.weight(1f)
                ) { onOpenUrl("https://www.google.com/search?udm=50") }
                NtpPill(
                    icon = Icons.Filled.Download,
                    label = "Downloads",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenDownloads
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Shortcut tiles
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xE61F1F1F))
                    .padding(vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    shortcuts.forEach { sc ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(76.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenUrl(sc.url) }
                                .padding(vertical = 6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF2A2A2A)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = sc.label.take(1).uppercase(),
                                    color = Color(0xFFE2E2E2),
                                    fontSize = 22.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = sc.label,
                                color = Color(0xFFC6C6C6),
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Saved passwords card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xE61F1F1F))
                    .padding(20.dp)
            ) {
                Text(
                    text = "Passwords",
                    color = Color(0xFFC6C6C6),
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF2B3A2B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VpnKey,
                            contentDescription = null,
                            tint = Color(0xFF90D96B),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (savedPasswordCount == 1) "1 saved password" else "$savedPasswordCount saved passwords",
                            color = Color(0xFFE2E2E2),
                            fontSize = 19.sp
                        )
                        Text(
                            text = "Stored on this device",
                            color = Color(0xFFC6C6C6),
                            fontSize = 14.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .align(Alignment.End)
                        .clip(CircleShape)
                        .background(Color(0xFF90D96B))
                        .clickable(onClick = onManagePasswords)
                        .padding(horizontal = 22.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Manage passwords",
                        color = Color(0xFF10281A),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun NtpPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(Color.White)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF1F1F1F),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = label, color = Color(0xFF1F1F1F), fontSize = 17.sp)
    }
}
