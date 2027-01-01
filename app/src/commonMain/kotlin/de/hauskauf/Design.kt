package de.hauskauf

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal val Ink = Color(0xff133B3C)
internal val Pine = Color(0xff006A60)
internal val Sage = Color(0xffDDF2E9)
internal val Fog = Color(0xffF3F7F6)
internal val Slate = Color(0xff536968)
internal val edge = RoundedCornerShape(14.dp)
internal val phoneWidth = 440.dp

@Composable
internal fun Theme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = lightColorScheme(
        primary = Pine, onPrimary = Color.White, surface = Color.White, background = Fog,
        onSurface = Ink, onBackground = Ink, onSurfaceVariant = Slate, outline = Color(0xff93A9A5),
        secondaryContainer = Sage, onSecondaryContainer = Ink
    )) {
        Surface(color = Fog, modifier = Modifier.fillMaxSize()) {
            Box(
                Modifier.fillMaxSize().safeDrawingPadding().imePadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(Modifier.widthIn(max = phoneWidth).fillMaxSize().testTag("phone-viewport")) {
                    content()
                }
            }
        }
    }
}

@Composable
internal fun Title(text: String, light: Boolean = false) {
    Text(text, fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold,
        letterSpacing = (-0.6).sp, color = if (light) Color.White else Ink,
        maxLines = 3, overflow = TextOverflow.Ellipsis)
}

@Composable
internal fun Hint(text: String, color: Color = Slate, modifier: Modifier = Modifier) {
    Text(text, modifier = modifier, color = color, fontSize = 14.sp, lineHeight = 20.sp)
}

@Composable
internal fun ExpandIndicator(open: Boolean, compact: Boolean = false) {
    Canvas(Modifier.size(if (compact) 24.dp else 40.dp)) {
        val radius = if (compact) 5.dp.toPx() else 9.dp.toPx()
        val rise = radius * (if (open) 0.3f else -0.3f)
        val tip = center - Offset(0f, rise)
        val width = if (compact) 2.dp.toPx() else 3.dp.toPx()
        drawLine(Pine, center + Offset(-radius, rise), tip, width, StrokeCap.Round)
        drawLine(Pine, tip, center + Offset(radius, rise), width, StrokeCap.Round)
    }
}

@Composable
internal fun Action(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick, enabled = enabled, shape = edge,
        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)) {
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

@Composable
internal fun Sheet(color: Color = Color.White, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().clip(edge).background(color).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
}

@Composable
fun ErrorPage(message: String) = Theme {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) { Text(message) }
}
