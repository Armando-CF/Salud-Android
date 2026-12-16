package app.savia.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

/** Fondos decorativos disponibles: clave guardada en ajustes y nombre visible. */
val WALLPAPERS: List<Pair<String, String>> = listOf(
    "none" to "Liso",
    "hearts" to "Corazones",
    "flowers" to "Flores",
    "stars" to "Estrellas",
)

/** Fondo decorativo elegido en Ajustes ("none" = liso). */
val LocalWallpaper = compositionLocalOf { "none" }

private val Rose = Color(0xFFD23F63)
private val Pink = Color(0xFFE8799A)
private val FlowerPink = Color(0xFFE08AA8)
private val Lilac = Color(0xFF9B7BD4)
private val Mint = Color(0xFF6FB7A0)
private val Gold = Color(0xFFE5B93C)
private val StarGold = Color(0xFFC79A1E)
private val StarBlue = Color(0xFF7A9BD4)

private val heartPath = Path().apply {
    moveTo(0f, 4f); cubicTo(-6f, -3f, -14f, 3f, -8f, 10f); lineTo(0f, 18f); lineTo(8f, 10f); cubicTo(14f, 3f, 6f, -3f, 0f, 4f); close()
}
private val starPath = Path().apply {
    moveTo(0f, -9f); lineTo(2.4f, -2.8f); lineTo(9f, -2.8f); lineTo(3.6f, 1.4f); lineTo(5.6f, 8f); lineTo(0f, 4f)
    lineTo(-5.6f, 8f); lineTo(-3.6f, 1.4f); lineTo(-9f, -2.8f); lineTo(-2.4f, -2.8f); close()
}

/** Una figura del mosaico: posición dentro de la baldosa de 120 unidades, giro, tamaño y color. */
private class Motif(val x: Float, val y: Float, val rot: Float, val size: Float, val color: Color)

private val HEARTS = listOf(Motif(22f, 18f, -12f, 1f, Rose), Motif(84f, 40f, 14f, 0.7f, Pink), Motif(46f, 78f, 8f, 0.55f, Rose), Motif(100f, 96f, -8f, 0.9f, Pink))
private val FLOWERS = listOf(Motif(24f, 24f, 0f, 1f, FlowerPink), Motif(86f, 50f, 0f, 0.7f, Lilac), Motif(40f, 88f, 0f, 0.6f, Mint), Motif(100f, 102f, 0f, 0.85f, FlowerPink))
private val STARS = listOf(Motif(20f, 22f, 0f, 1f, StarGold), Motif(82f, 40f, 0f, 0.6f, StarBlue), Motif(48f, 84f, 0f, 0.75f, StarBlue), Motif(102f, 100f, 0f, 0.95f, StarGold))

/** Dibuja el mosaico [name] sobre todo el lienzo. [tilePx] es el lado de la baldosa; [alpha] su intensidad. */
fun DrawScope.drawWallpaper(name: String, tilePx: Float, alpha: Float) {
    val motifs = when (name) {
        "hearts" -> HEARTS
        "flowers" -> FLOWERS
        "stars" -> STARS
        else -> return
    }
    val u = tilePx / 120f
    var ty = 0f
    while (ty < size.height) {
        var tx = 0f
        while (tx < size.width) {
            for (m in motifs) {
                translate(tx + m.x * u, ty + m.y * u) {
                    rotate(m.rot, Offset.Zero) {
                        scale(u * m.size, u * m.size, Offset.Zero) {
                            when (name) {
                                "hearts" -> drawPath(heartPath, m.color, alpha)
                                "stars" -> drawPath(starPath, m.color, alpha)
                                else -> {
                                    for (i in 0 until 5) rotate(72f * i, Offset.Zero) {
                                        drawOval(m.color, Offset(-4f, -13.5f), Size(8f, 13f), alpha)
                                    }
                                    drawCircle(Gold, 3.2f, Offset.Zero, alpha)
                                }
                            }
                        }
                    }
                }
            }
            tx += tilePx
        }
        ty += tilePx
    }
}

/** Pinta el fondo decorativo elegido detrás del contenido (las tarjetas, opacas, quedan encima). */
@Composable
fun Modifier.wallpaperBackground(): Modifier {
    val name = LocalWallpaper.current
    if (name == "none") return this
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return drawBehind { drawWallpaper(name, 120.dp.toPx(), if (dark) 0.16f else 0.2f) }
}

/** Muestra pequeña de un fondo para el selector de Ajustes. */
@Composable
fun WallpaperSwatch(name: String, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) { drawWallpaper(name, 60.dp.toPx(), 0.5f) }
}
