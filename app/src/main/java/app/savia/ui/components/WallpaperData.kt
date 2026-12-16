// GENERADO por web/scripts/gen-wallpapers.mjs — no editar a mano.
package app.savia.ui.components

/** Una capa de una figura: trazo SVG y color (ARGB). */
internal class WpLayer(val d: String, val color: Long)

/** Una figura dentro de la baldosa de 120 × 120: posición, giro, tamaño y capas. */
internal class WpItem(val x: Float, val y: Float, val rot: Float, val scale: Float, val layers: List<WpLayer>)

/** Intensidad del dibujo sobre el fondo de la pantalla (claro / oscuro) y opacidad de las tarjetas encima. */
internal const val WP_ALPHA_LIGHT = 0.6f
internal const val WP_ALPHA_DARK = 0.42f
internal const val WP_CARD_ALPHA = 0.76f

/** Fondos decorativos disponibles: clave guardada en ajustes y nombre visible. */
val WALLPAPERS: List<Pair<String, String>> = listOf(
    "none" to "Liso",
    "hearts" to "Corazones",
    "flowers" to "Flores",
    "stars" to "Estrellas",
    "cats" to "Gatitos",
    "dogs" to "Perritos",
    "suns" to "Solecitos",
)

internal val WALLPAPER_TILES: Map<String, List<WpItem>> = mapOf(
    "hearts" to listOf(
        WpItem(22f, 18f, -12f, 1f, listOf(
            WpLayer("M0 4 C-6 -3 -14 3 -8 10 L0 18 L8 10 C14 3 6 -3 0 4 Z", 0xFFD23F63),
        )),
        WpItem(84f, 40f, 14f, 0.7f, listOf(
            WpLayer("M0 4 C-6 -3 -14 3 -8 10 L0 18 L8 10 C14 3 6 -3 0 4 Z", 0xFFE8799A),
        )),
        WpItem(46f, 78f, 8f, 0.6f, listOf(
            WpLayer("M0 4 C-6 -3 -14 3 -8 10 L0 18 L8 10 C14 3 6 -3 0 4 Z", 0xFFE8799A),
        )),
        WpItem(100f, 96f, -8f, 0.9f, listOf(
            WpLayer("M0 4 C-6 -3 -14 3 -8 10 L0 18 L8 10 C14 3 6 -3 0 4 Z", 0xFFD23F63),
        )),
    ),
    "flowers" to listOf(
        WpItem(24f, 24f, 0f, 1f, listOf(
            WpLayer("M0 -13.5 A4 6.5 0 1 0 0 -0.5 A4 6.5 0 1 0 0 -13.5 Z M12.84 -4.17 A4 6.5 72 1 0 0.48 -0.15 A4 6.5 72 1 0 12.84 -4.17 Z M7.94 10.92 A4 6.5 144 1 0 0.29 0.4 A4 6.5 144 1 0 7.94 10.92 Z M-7.94 10.92 A4 6.5 216 1 0 -0.29 0.4 A4 6.5 216 1 0 -7.94 10.92 Z M-12.84 -4.17 A4 6.5 288 1 0 -0.48 -0.15 A4 6.5 288 1 0 -12.84 -4.17 Z", 0xFFE08AA8),
            WpLayer("M-3.2 0 a3.2 3.2 0 1 0 6.4 0 a3.2 3.2 0 1 0 -6.4 0 Z", 0xFFE5B93C),
        )),
        WpItem(86f, 50f, 20f, 0.7f, listOf(
            WpLayer("M0 -13.5 A4 6.5 0 1 0 0 -0.5 A4 6.5 0 1 0 0 -13.5 Z M12.84 -4.17 A4 6.5 72 1 0 0.48 -0.15 A4 6.5 72 1 0 12.84 -4.17 Z M7.94 10.92 A4 6.5 144 1 0 0.29 0.4 A4 6.5 144 1 0 7.94 10.92 Z M-7.94 10.92 A4 6.5 216 1 0 -0.29 0.4 A4 6.5 216 1 0 -7.94 10.92 Z M-12.84 -4.17 A4 6.5 288 1 0 -0.48 -0.15 A4 6.5 288 1 0 -12.84 -4.17 Z", 0xFF9B7BD4),
            WpLayer("M-3.2 0 a3.2 3.2 0 1 0 6.4 0 a3.2 3.2 0 1 0 -6.4 0 Z", 0xFFE5B93C),
        )),
        WpItem(40f, 88f, 0f, 0.65f, listOf(
            WpLayer("M0 -13.5 A4 6.5 0 1 0 0 -0.5 A4 6.5 0 1 0 0 -13.5 Z M12.84 -4.17 A4 6.5 72 1 0 0.48 -0.15 A4 6.5 72 1 0 12.84 -4.17 Z M7.94 10.92 A4 6.5 144 1 0 0.29 0.4 A4 6.5 144 1 0 7.94 10.92 Z M-7.94 10.92 A4 6.5 216 1 0 -0.29 0.4 A4 6.5 216 1 0 -7.94 10.92 Z M-12.84 -4.17 A4 6.5 288 1 0 -0.48 -0.15 A4 6.5 288 1 0 -12.84 -4.17 Z", 0xFF6FB7A0),
            WpLayer("M-3.2 0 a3.2 3.2 0 1 0 6.4 0 a3.2 3.2 0 1 0 -6.4 0 Z", 0xFFE5B93C),
        )),
        WpItem(100f, 102f, 30f, 0.85f, listOf(
            WpLayer("M0 -13.5 A4 6.5 0 1 0 0 -0.5 A4 6.5 0 1 0 0 -13.5 Z M12.84 -4.17 A4 6.5 72 1 0 0.48 -0.15 A4 6.5 72 1 0 12.84 -4.17 Z M7.94 10.92 A4 6.5 144 1 0 0.29 0.4 A4 6.5 144 1 0 7.94 10.92 Z M-7.94 10.92 A4 6.5 216 1 0 -0.29 0.4 A4 6.5 216 1 0 -7.94 10.92 Z M-12.84 -4.17 A4 6.5 288 1 0 -0.48 -0.15 A4 6.5 288 1 0 -12.84 -4.17 Z", 0xFFE08AA8),
            WpLayer("M-3.2 0 a3.2 3.2 0 1 0 6.4 0 a3.2 3.2 0 1 0 -6.4 0 Z", 0xFFE5B93C),
        )),
    ),
    "stars" to listOf(
        WpItem(20f, 22f, 0f, 1f, listOf(
            WpLayer("M0 -9 L2.4 -2.8 L9 -2.8 L3.6 1.4 L5.6 8 L0 4 L-5.6 8 L-3.6 1.4 L-9 -2.8 L-2.4 -2.8 Z", 0xFFE5B93C),
        )),
        WpItem(82f, 40f, 15f, 0.65f, listOf(
            WpLayer("M0 -9 L2.4 -2.8 L9 -2.8 L3.6 1.4 L5.6 8 L0 4 L-5.6 8 L-3.6 1.4 L-9 -2.8 L-2.4 -2.8 Z", 0xFF7A9BD4),
        )),
        WpItem(48f, 84f, -12f, 0.8f, listOf(
            WpLayer("M0 -9 L2.4 -2.8 L9 -2.8 L3.6 1.4 L5.6 8 L0 4 L-5.6 8 L-3.6 1.4 L-9 -2.8 L-2.4 -2.8 Z", 0xFF7A9BD4),
        )),
        WpItem(102f, 100f, 8f, 0.95f, listOf(
            WpLayer("M0 -9 L2.4 -2.8 L9 -2.8 L3.6 1.4 L5.6 8 L0 4 L-5.6 8 L-3.6 1.4 L-9 -2.8 L-2.4 -2.8 Z", 0xFFE5B93C),
        )),
    ),
    "cats" to listOf(
        WpItem(26f, 26f, -8f, 1.05f, listOf(
            WpLayer("M-9.5 -1 L-8.5 -11 L-1.5 -6.5 Z M9.5 -1 L8.5 -11 L1.5 -6.5 Z", 0xFFF4A860),
            WpLayer("M-7.8 -4 L-7.4 -8.6 L-4.2 -6.3 Z M7.8 -4 L7.4 -8.6 L4.2 -6.3 Z", 0xFFF7B6C4),
            WpLayer("M-9.5 1 a9.5 8 0 1 0 19 0 a9.5 8 0 1 0 -19 0 Z", 0xFFF4A860),
            WpLayer("M-7.6 3.6 a1.6 1 0 1 0 3.2 0 a1.6 1 0 1 0 -3.2 0 Z M4.4 3.6 a1.6 1 0 1 0 3.2 0 a1.6 1 0 1 0 -3.2 0 Z", 0xFFF7B6C4),
            WpLayer("M-5 0 a1.2 1.2 0 1 0 2.4 0 a1.2 1.2 0 1 0 -2.4 0 Z M2.6 0 a1.2 1.2 0 1 0 2.4 0 a1.2 1.2 0 1 0 -2.4 0 Z", 0xFF4A3B36),
            WpLayer("M-1.1 2.6 L1.1 2.6 L0 3.9 Z", 0xFFE8799A),
        )),
        WpItem(88f, 50f, 10f, 0.8f, listOf(
            WpLayer("M-9.5 -1 L-8.5 -11 L-1.5 -6.5 Z M9.5 -1 L8.5 -11 L1.5 -6.5 Z", 0xFFB9B4C7),
            WpLayer("M-7.8 -4 L-7.4 -8.6 L-4.2 -6.3 Z M7.8 -4 L7.4 -8.6 L4.2 -6.3 Z", 0xFFF7B6C4),
            WpLayer("M-9.5 1 a9.5 8 0 1 0 19 0 a9.5 8 0 1 0 -19 0 Z", 0xFFB9B4C7),
            WpLayer("M-7.6 3.6 a1.6 1 0 1 0 3.2 0 a1.6 1 0 1 0 -3.2 0 Z M4.4 3.6 a1.6 1 0 1 0 3.2 0 a1.6 1 0 1 0 -3.2 0 Z", 0xFFF7B6C4),
            WpLayer("M-5 0 a1.2 1.2 0 1 0 2.4 0 a1.2 1.2 0 1 0 -2.4 0 Z M2.6 0 a1.2 1.2 0 1 0 2.4 0 a1.2 1.2 0 1 0 -2.4 0 Z", 0xFF4A3B36),
            WpLayer("M-1.1 2.6 L1.1 2.6 L0 3.9 Z", 0xFFE8799A),
        )),
        WpItem(38f, 92f, 6f, 0.5f, listOf(
            WpLayer("M0 4 C-6 -3 -14 3 -8 10 L0 18 L8 10 C14 3 6 -3 0 4 Z", 0xFFE8799A),
        )),
        WpItem(96f, 104f, -6f, 0.9f, listOf(
            WpLayer("M-9.5 -1 L-8.5 -11 L-1.5 -6.5 Z M9.5 -1 L8.5 -11 L1.5 -6.5 Z", 0xFFF7D9A8),
            WpLayer("M-7.8 -4 L-7.4 -8.6 L-4.2 -6.3 Z M7.8 -4 L7.4 -8.6 L4.2 -6.3 Z", 0xFFF7B6C4),
            WpLayer("M-9.5 1 a9.5 8 0 1 0 19 0 a9.5 8 0 1 0 -19 0 Z", 0xFFF7D9A8),
            WpLayer("M-7.6 3.6 a1.6 1 0 1 0 3.2 0 a1.6 1 0 1 0 -3.2 0 Z M4.4 3.6 a1.6 1 0 1 0 3.2 0 a1.6 1 0 1 0 -3.2 0 Z", 0xFFF7B6C4),
            WpLayer("M-5 0 a1.2 1.2 0 1 0 2.4 0 a1.2 1.2 0 1 0 -2.4 0 Z M2.6 0 a1.2 1.2 0 1 0 2.4 0 a1.2 1.2 0 1 0 -2.4 0 Z", 0xFF4A3B36),
            WpLayer("M-1.1 2.6 L1.1 2.6 L0 3.9 Z", 0xFFE8799A),
        )),
    ),
    "dogs" to listOf(
        WpItem(26f, 26f, 8f, 1.05f, listOf(
            WpLayer("M-9 0 a9 8.5 0 1 0 18 0 a9 8.5 0 1 0 -18 0 Z", 0xFFE2B07A),
            WpLayer("M-6 -6.5 C-13.5 -9 -14.5 3 -10.5 5.5 C-8.5 2.5 -7.5 -2 -6 -6.5 Z M6 -6.5 C13.5 -9 14.5 3 10.5 5.5 C8.5 2.5 7.5 -2 6 -6.5 Z", 0xFFA9744B),
            WpLayer("M-4.2 3.6 a4.2 3.2 0 1 0 8.4 0 a4.2 3.2 0 1 0 -8.4 0 Z", 0xFFFFF4E6),
            WpLayer("M-1 5 L1 5 L1 6.6 Q0 7.6 -1 6.6 Z", 0xFFE8799A),
            WpLayer("M-1.6 2.4 a1.6 1.1 0 1 0 3.2 0 a1.6 1.1 0 1 0 -3.2 0 Z M-4.6 -1.5 a1.1 1.1 0 1 0 2.2 0 a1.1 1.1 0 1 0 -2.2 0 Z M2.4 -1.5 a1.1 1.1 0 1 0 2.2 0 a1.1 1.1 0 1 0 -2.2 0 Z", 0xFF4A3B36),
        )),
        WpItem(88f, 50f, -10f, 0.8f, listOf(
            WpLayer("M-9 0 a9 8.5 0 1 0 18 0 a9 8.5 0 1 0 -18 0 Z", 0xFFF3E3CE),
            WpLayer("M-6 -6.5 C-13.5 -9 -14.5 3 -10.5 5.5 C-8.5 2.5 -7.5 -2 -6 -6.5 Z M6 -6.5 C13.5 -9 14.5 3 10.5 5.5 C8.5 2.5 7.5 -2 6 -6.5 Z", 0xFFC9A27C),
            WpLayer("M-4.2 3.6 a4.2 3.2 0 1 0 8.4 0 a4.2 3.2 0 1 0 -8.4 0 Z", 0xFFFFF4E6),
            WpLayer("M-1 5 L1 5 L1 6.6 Q0 7.6 -1 6.6 Z", 0xFFE8799A),
            WpLayer("M-1.6 2.4 a1.6 1.1 0 1 0 3.2 0 a1.6 1.1 0 1 0 -3.2 0 Z M-4.6 -1.5 a1.1 1.1 0 1 0 2.2 0 a1.1 1.1 0 1 0 -2.2 0 Z M2.4 -1.5 a1.1 1.1 0 1 0 2.2 0 a1.1 1.1 0 1 0 -2.2 0 Z", 0xFF4A3B36),
        )),
        WpItem(40f, 90f, 0f, 0.5f, listOf(
            WpLayer("M0 -9 L2.4 -2.8 L9 -2.8 L3.6 1.4 L5.6 8 L0 4 L-5.6 8 L-3.6 1.4 L-9 -2.8 L-2.4 -2.8 Z", 0xFFE5B93C),
        )),
        WpItem(96f, 104f, 6f, 0.9f, listOf(
            WpLayer("M-9 0 a9 8.5 0 1 0 18 0 a9 8.5 0 1 0 -18 0 Z", 0xFFC9A27C),
            WpLayer("M-6 -6.5 C-13.5 -9 -14.5 3 -10.5 5.5 C-8.5 2.5 -7.5 -2 -6 -6.5 Z M6 -6.5 C13.5 -9 14.5 3 10.5 5.5 C8.5 2.5 7.5 -2 6 -6.5 Z", 0xFF8A5E3C),
            WpLayer("M-4.2 3.6 a4.2 3.2 0 1 0 8.4 0 a4.2 3.2 0 1 0 -8.4 0 Z", 0xFFFFF4E6),
            WpLayer("M-1 5 L1 5 L1 6.6 Q0 7.6 -1 6.6 Z", 0xFFE8799A),
            WpLayer("M-1.6 2.4 a1.6 1.1 0 1 0 3.2 0 a1.6 1.1 0 1 0 -3.2 0 Z M-4.6 -1.5 a1.1 1.1 0 1 0 2.2 0 a1.1 1.1 0 1 0 -2.2 0 Z M2.4 -1.5 a1.1 1.1 0 1 0 2.2 0 a1.1 1.1 0 1 0 -2.2 0 Z", 0xFF4A3B36),
        )),
    ),
    "suns" to listOf(
        WpItem(26f, 26f, 0f, 1.05f, listOf(
            WpLayer("M0 -13 L2.2 -8.5 L-2.2 -8.5 Z M9.19 -9.19 L7.57 -4.45 L4.45 -7.57 Z M13 0 L8.5 2.2 L8.5 -2.2 Z M9.19 9.19 L4.45 7.57 L7.57 4.45 Z M0 13 L-2.2 8.5 L2.2 8.5 Z M-9.19 9.19 L-7.57 4.45 L-4.45 7.57 Z M-13 0 L-8.5 -2.2 L-8.5 2.2 Z M-9.19 -9.19 L-4.45 -7.57 L-7.57 -4.45 Z", 0xFFF2A93B),
            WpLayer("M-7.5 0 a7.5 7.5 0 1 0 15 0 a7.5 7.5 0 1 0 -15 0 Z", 0xFFF7C948),
            WpLayer("M-5.8 1.8 a1.2 0.8 0 1 0 2.4 0 a1.2 0.8 0 1 0 -2.4 0 Z M3.4 1.8 a1.2 0.8 0 1 0 2.4 0 a1.2 0.8 0 1 0 -2.4 0 Z", 0xFFF59AA8),
            WpLayer("M-3.5 -1 a0.9 0.9 0 1 0 1.8 0 a0.9 0.9 0 1 0 -1.8 0 Z M1.7 -1 a0.9 0.9 0 1 0 1.8 0 a0.9 0.9 0 1 0 -1.8 0 Z M-2.8 1.6 Q0 5 2.8 1.6 Q0 3.4 -2.8 1.6 Z", 0xFF7A4B12),
        )),
        WpItem(88f, 52f, 18f, 0.75f, listOf(
            WpLayer("M0 -13 L2.2 -8.5 L-2.2 -8.5 Z M9.19 -9.19 L7.57 -4.45 L4.45 -7.57 Z M13 0 L8.5 2.2 L8.5 -2.2 Z M9.19 9.19 L4.45 7.57 L7.57 4.45 Z M0 13 L-2.2 8.5 L2.2 8.5 Z M-9.19 9.19 L-7.57 4.45 L-4.45 7.57 Z M-13 0 L-8.5 -2.2 L-8.5 2.2 Z M-9.19 -9.19 L-4.45 -7.57 L-7.57 -4.45 Z", 0xFFF2A93B),
            WpLayer("M-7.5 0 a7.5 7.5 0 1 0 15 0 a7.5 7.5 0 1 0 -15 0 Z", 0xFFF7C948),
            WpLayer("M-5.8 1.8 a1.2 0.8 0 1 0 2.4 0 a1.2 0.8 0 1 0 -2.4 0 Z M3.4 1.8 a1.2 0.8 0 1 0 2.4 0 a1.2 0.8 0 1 0 -2.4 0 Z", 0xFFF59AA8),
            WpLayer("M-3.5 -1 a0.9 0.9 0 1 0 1.8 0 a0.9 0.9 0 1 0 -1.8 0 Z M1.7 -1 a0.9 0.9 0 1 0 1.8 0 a0.9 0.9 0 1 0 -1.8 0 Z M-2.8 1.6 Q0 5 2.8 1.6 Q0 3.4 -2.8 1.6 Z", 0xFF7A4B12),
        )),
        WpItem(40f, 92f, 0f, 0.5f, listOf(
            WpLayer("M0 4 C-6 -3 -14 3 -8 10 L0 18 L8 10 C14 3 6 -3 0 4 Z", 0xFFF59AA8),
        )),
        WpItem(98f, 104f, -12f, 0.9f, listOf(
            WpLayer("M0 -13 L2.2 -8.5 L-2.2 -8.5 Z M9.19 -9.19 L7.57 -4.45 L4.45 -7.57 Z M13 0 L8.5 2.2 L8.5 -2.2 Z M9.19 9.19 L4.45 7.57 L7.57 4.45 Z M0 13 L-2.2 8.5 L2.2 8.5 Z M-9.19 9.19 L-7.57 4.45 L-4.45 7.57 Z M-13 0 L-8.5 -2.2 L-8.5 2.2 Z M-9.19 -9.19 L-4.45 -7.57 L-7.57 -4.45 Z", 0xFFF2A93B),
            WpLayer("M-7.5 0 a7.5 7.5 0 1 0 15 0 a7.5 7.5 0 1 0 -15 0 Z", 0xFFF7C948),
            WpLayer("M-5.8 1.8 a1.2 0.8 0 1 0 2.4 0 a1.2 0.8 0 1 0 -2.4 0 Z M3.4 1.8 a1.2 0.8 0 1 0 2.4 0 a1.2 0.8 0 1 0 -2.4 0 Z", 0xFFF59AA8),
            WpLayer("M-3.5 -1 a0.9 0.9 0 1 0 1.8 0 a0.9 0.9 0 1 0 -1.8 0 Z M1.7 -1 a0.9 0.9 0 1 0 1.8 0 a0.9 0.9 0 1 0 -1.8 0 Z M-2.8 1.6 Q0 5 2.8 1.6 Q0 3.4 -2.8 1.6 Z", 0xFF7A4B12),
        )),
    ),
)
