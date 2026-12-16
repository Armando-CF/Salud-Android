package app.savia.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/** Fondo decorativo elegido en Ajustes ("none" = liso). Las figuras están en WallpaperData.kt (generado). */
val LocalWallpaper = compositionLocalOf { "none" }

/** Trazos ya convertidos, para no volver a interpretar el texto SVG en cada dibujo. */
private val pathCache = HashMap<String, Path>()
private fun pathOf(d: String): Path = pathCache.getOrPut(d) { PathParser().parsePathString(d).toPath() }

/** Dibuja el mosaico [name] sobre todo el lienzo. [tilePx] es el lado de la baldosa; [alpha] su intensidad. */
fun DrawScope.drawWallpaper(name: String, tilePx: Float, alpha: Float) {
    val items = WALLPAPER_TILES[name] ?: return
    val u = tilePx / 120f
    drawIntoCanvas { canvas ->
        // Todo el mosaico va en una capa con la opacidad final: así las capas de una figura no se transparentan entre sí.
        canvas.saveLayer(Rect(Offset.Zero, size), Paint().apply { this.alpha = alpha })
        var ty = 0f
        while (ty < size.height) {
            var tx = 0f
            while (tx < size.width) {
                for (it in items) {
                    translate(tx + it.x * u, ty + it.y * u) {
                        rotate(it.rot, Offset.Zero) {
                            scale(u * it.scale, u * it.scale, Offset.Zero) {
                                for (l in it.layers) drawPath(pathOf(l.d), Color(l.color))
                            }
                        }
                    }
                }
                tx += tilePx
            }
            ty += tilePx
        }
        canvas.restore()
    }
}

/** Pinta el fondo decorativo elegido detrás del contenido. */
@Composable
fun Modifier.wallpaperBackground(): Modifier {
    val name = LocalWallpaper.current
    if (name == "none") return this
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return drawBehind { drawWallpaper(name, 120.dp.toPx(), if (dark) WP_ALPHA_DARK else WP_ALPHA_LIGHT) }
}

/** Con fondo decorativo las tarjetas son ligeramente translúcidas para que el dibujo se vea en toda la pantalla. */
@Composable
fun Color.overWallpaper(): Color = if (LocalWallpaper.current == "none") this else copy(alpha = alpha * WP_CARD_ALPHA)

/** Muestra pequeña de un fondo para el selector de Ajustes. */
@Composable
fun WallpaperSwatch(name: String, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) { drawWallpaper(name, 64.dp.toPx(), 0.95f) }
}
