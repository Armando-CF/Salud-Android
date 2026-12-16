package app.savia.ui.cycle

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import app.savia.Savia
import app.savia.cycle.PhaseGuide
import app.savia.cycle.PhaseInfo
import app.savia.cycle.PhaseKey
import app.savia.cycle.PhaseLayout
import app.savia.ui.components.InfoNote
import app.savia.ui.components.SaviaScaffold
import app.savia.ui.components.SectionCard
import app.savia.ui.nav.back
import app.savia.ui.theme.SaviaColors
import app.savia.ui.theme.SaviaTheme
import app.savia.ui.wellbeing.PeopleOnlyScreen
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private fun SaviaColors.phase(key: PhaseKey): Color = when (key) {
    PhaseKey.MENSTRUAL -> period
    PhaseKey.FOLICULAR -> good
    PhaseKey.OVULACION -> ovulation
    PhaseKey.LUTEA -> warn
}

/** Guía interactiva "Conoce tu ciclo": qué pasa cada día en las hormonas, el ovario y el útero. */
@Composable
fun CyclePhasesScreen(nav: NavController) {
    if (Savia.isPet) {
        PeopleOnlyScreen("Conoce tu ciclo") { nav.back() }
        return
    }
    val state = rememberCycleState()
    SaviaScaffold(title = "Conoce tu ciclo", subtitle = "Qué pasa en cada fase", onBack = { nav.back() }) { pad ->
        if (!state.loaded) return@SaviaScaffold
        val a = state.analysis
        // analyze() ya devuelve las duraciones de Ajustes cuando aún no hay ciclos registrados.
        val layout = remember(a.cycleLength, a.periodLength, a.lutealLength) {
            PhaseGuide.layout(a.cycleLength, a.periodLength, a.lutealLength)
        }
        val todayDay = state.status.cycleDay?.takeIf { it in 1..layout.cycleLength }
        var picked by rememberSaveable { mutableStateOf<Int?>(null) }
        var open by rememberSaveable { mutableStateOf<Int?>(null) }
        val day = (picked ?: todayDay ?: 1).coerceIn(1, layout.cycleLength)
        val key = PhaseGuide.phaseOfDay(layout, day)
        val info = PhaseGuide.info(key)
        val colors = SaviaTheme.colors

        Column(
            Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionCard {
                Text(
                    "El ciclo menstrual tiene cuatro momentos. Desliza sobre la gráfica o toca una fase para ver qué ocurre en el cuerpo cada día." +
                        if (a.hasData) " Está ajustada a tu ciclo de ${layout.cycleLength} días." else " Se muestra un ciclo típico de ${layout.cycleLength} días.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                PhaseTabs(key) { picked = PhaseGuide.middleDay(layout, it) }
                Spacer(Modifier.height(10.dp))
                HormoneChart(layout, day, todayDay) { picked = it }
                Spacer(Modifier.height(6.dp))
                HormoneLegend()
                Slider(
                    value = day.toFloat(),
                    onValueChange = { picked = it.roundToInt() },
                    valueRange = 1f..layout.cycleLength.toFloat(),
                    steps = (layout.cycleLength - 2).coerceAtLeast(0),
                    colors = SliderDefaults.colors(
                        thumbColor = colors.phase(key), activeTrackColor = colors.phase(key),
                        activeTickColor = Color.Transparent, inactiveTickColor = Color.Transparent,
                    ),
                    modifier = Modifier.semantics { contentDescription = "Día del ciclo" },
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.Bottom) {
                        Text("Día $day", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.testTag("ph-day"))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (day == todayDay) "hoy" else "de ${layout.cycleLength}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 3.dp),
                        )
                    }
                    if (todayDay != null && day != todayDay) {
                        FilledTonalButton(onClick = { picked = null }) { Text("Ir a hoy (día $todayDay)") }
                    }
                }
            }

            SectionCard {
                val range = layout.range(key)
                Text(
                    "Días ${range.first}" + (if (range.last > range.first) " a ${range.last}" else "") + " · ${info.tagline}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.phase(key),
                )
                Text(info.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, modifier = Modifier.testTag("ph-name"))
                Spacer(Modifier.height(6.dp))
                PhaseSceneCanvas(layout, day)
                PhaseText(info, PhaseGuide.fertilityLevel(layout, day))
            }

            SectionCard(title = "Preguntas frecuentes") {
                PhaseGuide.FAQ.forEachIndexed { i, (q, ans) ->
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { open = if (open == i) null else i }
                            .semantics { stateDescription = if (open == i) "Abierta" else "Cerrada" }
                            .heightIn(min = 52.dp)
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(q, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Icon(if (open == i) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    AnimatedVisibility(open == i) {
                        Text(ans, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 12.dp))
                    }
                }
            }
            InfoNote("Las curvas y los días son ilustrativos: cada cuerpo es distinto y un mismo cuerpo cambia de un ciclo a otro. Esta guía es educativa y no sustituye una consulta médica; las estimaciones no sirven como método anticonceptivo.")
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PhaseTabs(current: PhaseKey, onPick: (PhaseKey) -> Unit) {
    val colors = SaviaTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        for (p in PhaseGuide.PHASES) {
            val on = p.key == current
            val c = colors.phase(p.key)
            val onColor = if (colors.isDark) Color(0xFF121614) else Color.White
            Column(
                Modifier
                    .weight(if (p.key == PhaseKey.MENSTRUAL) 1.4f else 1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (on) c else Color.Transparent)
                    .border(1.dp, if (on) c else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                    .clickable(role = Role.Tab) { onPick(p.key) }
                    .semantics { selected = on }
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 2.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(Modifier.size(width = 22.dp, height = 5.dp).clip(CircleShape).background(if (on) onColor else c))
                Spacer(Modifier.height(5.dp))
                Text(
                    p.shortName,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                    color = if (on) onColor else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun hormoneSeries(): List<Triple<String, Color, (app.savia.cycle.Hormones) -> Double>> {
    val c = SaviaTheme.colors
    return listOf(
        Triple("Estrógeno", c.period) { it.estrogen },
        Triple("Progesterona", c.warn) { it.progesterone },
        Triple("LH", c.ovulation) { it.lh },
        Triple("FSH", c.fertile) { it.fsh },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HormoneLegend() {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        for ((label, color) in hormoneSeries()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(color))
                Spacer(Modifier.width(5.dp))
                Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun DrawScope.label(tm: TextMeasurer, text: String, cx: Float, top: Float, style: TextStyle) {
    val m = tm.measure(text, style, maxLines = 1, softWrap = false)
    val x = (cx - m.size.width / 2f).coerceIn(0f, (size.width - m.size.width).coerceAtLeast(0f))
    drawText(m, topLeft = Offset(x, top))
}

/** Curvas de las cuatro hormonas con las fases de fondo; se toca o se arrastra para elegir el día. */
@Composable
private fun HormoneChart(l: PhaseLayout, day: Int, today: Int?, onPick: (Int) -> Unit) {
    val colors = SaviaTheme.colors
    val series = hormoneSeries()
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val ink = MaterialTheme.colorScheme.onSurface
    val tm = rememberTextMeasurer()
    val pick by rememberUpdatedState(onPick)
    val small = TextStyle(fontSize = 10.sp, color = muted)
    val bold = small.copy(fontWeight = FontWeight.Bold)
    fun dayAt(px: Float, width: Float): Int = ((px / width) * l.cycleLength + 0.5f).roundToInt().coerceIn(1, l.cycleLength)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(176.dp)
            .semantics { contentDescription = "Hormonas a lo largo del ciclo. Día $day seleccionado." }
            .pointerInput(l) { detectTapGestures { pick(dayAt(it.x, size.width.toFloat())) } }
            .pointerInput(l) { detectHorizontalDragGestures { change, _ -> change.consume(); pick(dayAt(change.position.x, size.width.toFloat())) } },
    ) {
        val top = 24.dp.toPx()
        val bottom = 20.dp.toPx()
        val w = size.width
        val h = size.height - top - bottom
        fun x(d: Float) = ((d - 0.5f) / l.cycleLength) * w
        fun y(v: Double) = top + (1 - v.toFloat()) * h

        for (p in PhaseGuide.PHASES) {
            val r = l.range(p.key)
            val x0 = x(r.first - 0.5f)
            val x1 = x(r.last + 0.5f)
            val c = colors.phase(p.key)
            drawRect(c.copy(alpha = if (colors.isDark) 0.2f else 0.13f), topLeft = Offset(x0, top), size = Size(x1 - x0, h))
            drawRoundRect(c, topLeft = Offset(x0 + 1.dp.toPx(), top - 6.dp.toPx()), size = Size(x1 - x0 - 2.dp.toPx(), 4.dp.toPx()), cornerRadius = CornerRadius(2.dp.toPx()))
            val m = tm.measure(p.shortName, bold, maxLines = 1, softWrap = false)
            if (m.size.width < x1 - x0 - 2.dp.toPx()) drawText(m, topLeft = Offset((x0 + x1) / 2 - m.size.width / 2f, top - 8.dp.toPx() - m.size.height))
        }
        for ((_, color, pickValue) in series) {
            val path = Path()
            var s = 1f
            var first = true
            while (s <= l.cycleLength) {
                val py = y(pickValue(PhaseGuide.hormonesAt(l, s.toDouble())))
                if (first) path.moveTo(x(s), py) else path.lineTo(x(s), py)
                first = false
                s += 0.25f
            }
            drawPath(path, color, style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        var lastRight = -1f
        for (d in listOf(1, l.range(PhaseKey.FOLICULAR).first, l.ovulationDay, l.range(PhaseKey.LUTEA).first, l.cycleLength).distinct()) {
            val m = tm.measure(d.toString(), small)
            val left = (x(d.toFloat()) - m.size.width / 2f).coerceIn(0f, w - m.size.width)
            if (left > lastRight + 3.dp.toPx()) {
                drawText(m, topLeft = Offset(left, size.height - m.size.height))
                lastRight = left + m.size.width
            }
        }
        if (today != null) drawCircle(ink, 3.dp.toPx(), Offset(x(today.toFloat()), top + h + 4.dp.toPx()))
        val mx = x(day.toFloat())
        drawLine(ink, Offset(mx, top - 2.dp.toPx()), Offset(mx, top + h), strokeWidth = 1.6.dp.toPx())
        drawCircle(ink, 5.dp.toPx(), Offset(mx, top - 2.dp.toPx()))
    }
}

/** Ilustración: el ovario (folículo, óvulo, cuerpo lúteo), la trompa y el endometrio del útero ese día. */
@Composable
private fun PhaseSceneCanvas(l: PhaseLayout, day: Int) {
    val s = PhaseGuide.sceneAt(l, day)
    val c = SaviaTheme.colors
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val surface = MaterialTheme.colorScheme.surfaceContainerLowest
    val tm = rememberTextMeasurer()
    val ovaryLabel = when {
        s.follicle > 0 -> if (s.follicle > 0.8) "Folículo maduro" else "Folículo creciendo"
        s.corpus > 0.5 -> "Cuerpo lúteo"
        else -> "Cuerpo lúteo reabsorbiéndose"
    }
    val uterusLabel = when {
        s.shedding -> "El endometrio se desprende"
        s.lining > 0.85 -> "Endometrio grueso y listo"
        else -> "Endometrio engrosándose"
    }
    // En oscuro los tonos "soft" del tema son muy claros para un relleno grande: se usa el color con poca opacidad.
    val periodSoft = if (c.isDark) c.period.copy(alpha = 0.22f) else c.periodSoft
    val fertileSoft = if (c.isDark) c.fertile.copy(alpha = 0.3f) else c.fertileSoft
    Canvas(
        Modifier.fillMaxWidth().aspectRatio(360f / 150f).semantics {
            contentDescription = "Ilustración del ovario y el útero. $ovaryLabel. $uterusLabel."
        },
    ) {
        val k = size.width / 360f
        fun o(x: Double, y: Double) = Offset(x.toFloat() * k, y.toFloat() * k)
        fun o(x: Int, y: Int) = Offset(x * k, y * k)
        val thin = Stroke(1.5f * k)
        val note = TextStyle(fontSize = 10.5.sp, color = muted)
        val name = TextStyle(fontSize = 11.sp, color = muted, fontWeight = FontWeight.Bold)

        // Ovario
        drawOval(periodSoft, topLeft = o(18, 32), size = Size(112 * k, 84 * k))
        drawOval(c.period, topLeft = o(18, 32), size = Size(112 * k, 84 * k), style = thin)
        for ((cx, cy, r) in listOf(Triple(40, 92, 5), Triple(58, 104, 4), Triple(100, 98, 5), Triple(108, 62, 4))) {
            drawCircle(surface, r * k, o(cx, cy), alpha = 0.8f)
            drawCircle(c.period, r * k, o(cx, cy), alpha = 0.8f, style = Stroke(1f * k))
        }
        if (s.follicle > 0) {
            val r = (6 + s.follicle * 20).toFloat() * k
            drawCircle(surface, r, o(72, 66))
            drawCircle(fertileSoft, r, o(72, 66))
            drawCircle(c.fertile, r, o(72, 66), style = thin)
            drawCircle(c.ovulation, 4.5f * k, o(72 + s.follicle * 8, 66 - s.follicle * 6))
        } else if (s.corpus > 0) {
            val r = (8 + s.corpus * 16).toFloat() * k
            drawCircle(c.warn, r, o(72, 66), alpha = (0.35 + s.corpus * 0.5).toFloat())
            drawCircle(c.warn, r, o(72, 66), style = thin)
        }
        label(tm, "Ovario", 74 * k, 124 * k, name)
        label(tm, ovaryLabel, 74 * k, 4 * k, note)

        // Trompa y óvulo viajando
        val tube = Path().apply {
            moveTo(128 * k, 60 * k)
            cubicTo(160 * k, 20 * k, 200 * k, 20 * k, 228 * k, 52 * k)
        }
        drawPath(tube, c.bodyStroke, alpha = 0.45f, style = Stroke(7 * k, cap = StrokeCap.Round))
        if (s.eggTravel > 0 && s.eggTravel < 1) {
            val ex = 118 + s.eggTravel * 96
            val ey = 46 - sin(s.eggTravel * PI) * 22
            drawCircle(c.ovulation, 6 * k, o(ex, ey))
            val m = tm.measure("Óvulo", TextStyle(fontSize = 10.sp, color = c.ovulation, fontWeight = FontWeight.Bold))
            drawText(m, topLeft = Offset(ex.toFloat() * k - m.size.width / 2f, (ey.toFloat() - 8) * k - m.size.height))
        }

        // Útero: pared y endometrio
        val wall = Path().apply {
            moveTo(228 * k, 34 * k)
            quadraticTo(286 * k, 24 * k, 344 * k, 34 * k)
            lineTo(330 * k, 110 * k)
            quadraticTo(286 * k, 128 * k, 242 * k, 110 * k)
            close()
        }
        drawPath(wall, periodSoft)
        drawPath(wall, c.period, style = thin)
        val lh = (6 + s.lining * 26).toFloat()
        val lining = Path().apply {
            moveTo(246 * k, 46 * k)
            quadraticTo(286 * k, 38 * k, 326 * k, 46 * k)
            lineTo((318 - lh * 0.25f) * k, (56 + lh) * k)
            quadraticTo(286 * k, (62 + lh) * k, (254 + lh * 0.25f) * k, (56 + lh) * k)
            close()
        }
        drawPath(lining, c.period, alpha = (0.35 + s.lining * 0.5).toFloat())
        if (s.shedding) {
            listOf(270, 286, 302).forEachIndexed { i, cx ->
                val y0 = (112 + i % 2 * 4).toFloat()
                val drop = Path().apply {
                    moveTo(cx * k, y0 * k)
                    quadraticTo((cx - 4) * k, (y0 + 6) * k, cx * k, (y0 + 9) * k)
                    quadraticTo((cx + 4) * k, (y0 + 6) * k, cx * k, y0 * k)
                }
                drawPath(drop, c.period)
            }
        }
        label(tm, "Útero", 286 * k, 132 * k, name)
        label(tm, uterusLabel, 286 * k, 4 * k, note)
    }
}

@Composable
private fun PhaseText(info: PhaseInfo, fertility: Int) {
    val colors = SaviaTheme.colors
    @Composable
    fun heading(t: String) {
        Text(t, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 14.dp, bottom = 4.dp))
    }
    @Composable
    fun bullets(items: List<String>) {
        for (t in items) {
            Row(Modifier.padding(vertical = 3.dp)) {
                Box(Modifier.padding(top = 8.dp, end = 10.dp).size(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurfaceVariant))
                Text(t, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
    heading("Qué pasa en el cuerpo")
    bullets(info.body)
    heading("Las hormonas")
    Text(info.hormones, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    heading("Cómo puedes sentirte")
    bullets(info.feel)
    heading("Qué puede ayudar")
    bullets(info.tips)
    heading("Posibilidad de embarazo")
    Row(
        Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 8.dp).semantics {
            contentDescription = "Posibilidad de embarazo: " + listOf("muy baja", "baja", "media", "alta")[fertility]
        },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        for (i in 0 until 3) {
            Box(
                Modifier.weight(1f).height(8.dp).clip(CircleShape)
                    .background(if (i < fertility) colors.fertile else MaterialTheme.colorScheme.surfaceVariant),
            )
        }
    }
    Text(info.fertility, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
