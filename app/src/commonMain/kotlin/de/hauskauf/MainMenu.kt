package de.hauskauf

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal enum class MainDestination(val label: String, val description: String) {
    Structure("Struktur", "Objektstruktur"),
    Catalog("Katalog", "Gesamter Prüfkatalog"),
    Listing("Inserat", "Inserat prüfen"),
    Agent("Makler", "Maklerfragen öffnen"),
    Protocol("Protokoll", "Objektprotokoll")
}

@Composable
internal fun MainMenu(selected: MainDestination, choose: (MainDestination) -> Unit) {
    NavigationBar(windowInsets = WindowInsets(0, 0, 0, 0), modifier = Modifier.testTag("main-menu")) {
        MainDestination.entries.forEach { destination ->
            val active = selected == destination
            Column(
                Modifier.weight(1f).heightIn(min = 64.dp)
                    .testTag("main-menu-${destination.name}")
                    .selectable(selected = active, role = Role.Tab, onClick = { choose(destination) })
                    .semantics { contentDescription = destination.description }
                    .padding(horizontal = 2.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
            ) {
                val color = if (active) Ink else Slate
                Surface(
                    modifier = Modifier.width(48.dp).height(32.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = if (active) Sage else androidx.compose.ui.graphics.Color.Transparent,
                    contentColor = color
                ) {
                    Box(contentAlignment = Alignment.Center) { DestinationIcon(destination) }
                }
                Text(
                    destination.label,
                    color = color,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 0.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DestinationIcon(destination: MainDestination) {
    val color = LocalContentColor.current
    Canvas(Modifier.size(24.dp)) {
        val shape = Path().apply {
            fun move(x: Float, y: Float) = moveTo(size.width * x, size.height * y)
            fun line(x: Float, y: Float) = lineTo(size.width * x, size.height * y)
            when (destination) {
                MainDestination.Structure -> {
                    move(.10f, .43f)
                    line(.50f, .12f)
                    line(.90f, .43f)
                    move(.21f, .35f)
                    line(.21f, .88f)
                    line(.79f, .88f)
                    line(.79f, .35f)
                    move(.42f, .88f)
                    line(.42f, .62f)
                    line(.58f, .62f)
                    line(.58f, .88f)
                }
                MainDestination.Catalog -> {
                    move(.13f, .18f)
                    line(.43f, .18f)
                    line(.50f, .26f)
                    line(.57f, .18f)
                    line(.87f, .18f)
                    line(.87f, .80f)
                    line(.57f, .80f)
                    line(.50f, .86f)
                    line(.43f, .80f)
                    line(.13f, .80f)
                    close()
                    move(.50f, .26f)
                    line(.50f, .86f)
                }
                MainDestination.Listing -> {
                    move(.22f, .13f)
                    line(.59f, .13f)
                    line(.78f, .33f)
                    line(.78f, .87f)
                    line(.22f, .87f)
                    close()
                    move(.59f, .13f)
                    line(.59f, .33f)
                    line(.78f, .33f)
                    move(.35f, .53f)
                    line(.65f, .53f)
                    move(.35f, .69f)
                    line(.65f, .69f)
                }
                MainDestination.Protocol -> {
                    move(.19f, .13f)
                    line(.81f, .13f)
                    line(.81f, .87f)
                    line(.19f, .87f)
                    close()
                    move(.33f, .35f)
                    line(.67f, .35f)
                    move(.33f, .51f)
                    line(.67f, .51f)
                    move(.33f, .67f)
                    line(.58f, .67f)
                }
                MainDestination.Agent -> {
                    move(.14f, .19f)
                    line(.86f, .19f)
                    line(.86f, .72f)
                    line(.44f, .72f)
                    line(.25f, .88f)
                    line(.25f, .72f)
                    line(.14f, .72f)
                    close()
                    move(.34f, .40f)
                    line(.66f, .40f)
                    move(.34f, .52f)
                    line(.57f, .52f)
                }
            }
        }
        drawPath(shape, color, style = Stroke(1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
