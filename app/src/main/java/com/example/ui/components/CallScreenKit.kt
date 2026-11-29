package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

/**
 * Look & feel of the Google Phone in-call screen (dark grey surface, big round avatar,
 * rounded bottom control panel, coral end-call pill). Shared by the in-app call screen and
 * the lock-screen call screen so both always look identical.
 */
object CallUi {
    val Background = Color(0xFF202020)
    val Panel = Color(0xFF2A2A2A)
    val ButtonDark = Color(0xFF131313)
    val ButtonActive = Color(0xFFE3E3E3)
    val EndRed = Color(0xFFEF6A5E)
    val AnswerGreen = Color(0xFF6DD58C)
    val CarrierPink = Color(0xFFF48FB1)
    val TextPrimary = Color(0xFFE8E8E8)
    val TextSecondary = Color(0xFFB8B8B8)
    val IconOnPill = Color(0xFF1B1B1B)

    private val avatarPalette = listOf(
        Color(0xFF783603),
        Color(0xFF1E5C8C),
        Color(0xFF5B3A8E),
        Color(0xFF176B50),
        Color(0xFF8E2F4B),
        Color(0xFF4F5B66)
    )

    fun avatarColor(seed: String): Color {
        if (seed.isBlank()) return avatarPalette[0]
        return avatarPalette[abs(seed.hashCode()) % avatarPalette.size]
    }

    fun avatarInitial(name: String): String {
        val first = name.trim().firstOrNull { it.isLetter() }
        return first?.uppercaseChar()?.toString() ?: "#"
    }
}

/** Status line (timer / "Incoming call"), big contact name and "carrier + number" line. */
@Composable
fun CallHeader(
    status: String,
    name: String,
    carrier: String?,
    number: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = status,
            color = CallUi.TextSecondary,
            fontSize = 18.sp,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = name,
            color = CallUi.TextPrimary,
            fontSize = 44.sp,
            fontWeight = FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        if (!carrier.isNullOrBlank() || !number.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (!carrier.isNullOrBlank()) {
                    Text(
                        text = carrier,
                        color = CallUi.CarrierPink,
                        fontSize = 18.sp,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                if (!number.isNullOrBlank()) {
                    Text(
                        text = number,
                        color = CallUi.TextPrimary,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** Big round avatar with the contact's initial. */
@Composable
fun CallAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 136.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(CallUi.avatarColor(name)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = CallUi.avatarInitial(name),
            color = Color(0xFFFFF3EC),
            fontSize = (size.value * 0.62f).sp,
            fontWeight = FontWeight.Normal
        )
    }
}

/** Rounded bottom panel that holds the call controls. */
@Composable
fun CallBottomPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(CallUi.Panel)
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

/** Dark pill toggle (Keypad / Mute / Speaker / More) with its label underneath. */
@Composable
fun CallPillButton(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(width = 74.dp, height = 58.dp)
                .clip(CircleShape)
                .background(if (active) CallUi.ButtonActive else CallUi.ButtonDark)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color.Black else Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = label, color = CallUi.TextSecondary, fontSize = 13.sp, maxLines = 1)
    }
}

/** Wide coloured pill used for End call, Decline and Answer. */
@Composable
fun CallPill(
    color: Color,
    icon: ImageVector,
    description: String,
    modifier: Modifier = Modifier,
    width: Dp = 156.dp,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(width = width, height = 61.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = CallUi.IconOnPill,
            modifier = Modifier.size(30.dp)
        )
    }
}

/** Inline DTMF keypad shown in place of the avatar while the call is active. */
@Composable
fun CallDtmfPad(
    onDigit: (Char) -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = listOf(
        listOf('1', '2', '3'),
        listOf('4', '5', '6'),
        listOf('7', '8', '9'),
        listOf('*', '0', '#')
    )
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                row.forEach { digit ->
                    Box(
                        modifier = Modifier
                            .size(width = 72.dp, height = 52.dp)
                            .clip(CircleShape)
                            .background(CallUi.ButtonDark)
                            .clickable { onDigit(digit) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = digit.toString(),
                            color = Color.White,
                            fontSize = 24.sp
                        )
                    }
                }
            }
        }
    }
}
