// Genera los fondos decorativos para las dos apps a partir de una sola definición:
//   web/src/styles/wallpapers.css  y  app/.../ui/components/WallpaperData.kt
// Uso: node scripts/gen-wallpapers.mjs
import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const here = path.dirname(fileURLToPath(import.meta.url))
const r = (n) => +n.toFixed(2)
const ell = (cx, cy, rx, ry = rx) => `M${r(cx - rx)} ${cy} a${rx} ${ry} 0 1 0 ${r(rx * 2)} 0 a${rx} ${ry} 0 1 0 ${r(-rx * 2)} 0 Z`
const mirror = (pts) => pts.map(([x, y]) => [-x, y])
const poly = (pts) => 'M' + pts.map(([x, y]) => `${x} ${y}`).join(' L') + ' Z'

const HEART = 'M0 4 C-6 -3 -14 3 -8 10 L0 18 L8 10 C14 3 6 -3 0 4 Z'
const STAR = 'M0 -9 L2.4 -2.8 L9 -2.8 L3.6 1.4 L5.6 8 L0 4 L-5.6 8 L-3.6 1.4 L-9 -2.8 L-2.4 -2.8 Z'
const DARK = '#4A3B36'

const heart = (c) => [{ d: HEART, fill: c }]
const star = (c) => [{ d: STAR, fill: c }]
function flower(c) {
  let d = ''
  for (let i = 0; i < 5; i++) {
    const a = (i * 72 * Math.PI) / 180, s = Math.sin(a), k = Math.cos(a)
    // pétalo: elipse (rx 4, ry 6.5) centrada a 7 del centro, girada
    const p1 = [7 * s + 6.5 * s, -7 * k - 6.5 * k], p2 = [7 * s - 6.5 * s, -7 * k + 6.5 * k]
    d += `M${r(p1[0])} ${r(p1[1])} A4 6.5 ${i * 72} 1 0 ${r(p2[0])} ${r(p2[1])} A4 6.5 ${i * 72} 1 0 ${r(p1[0])} ${r(p1[1])} Z `
  }
  return [{ d: d.trim(), fill: c }, { d: ell(0, 0, 3.2), fill: '#E5B93C' }]
}
function cat(c) {
  const ear = [[-9.5, -1], [-8.5, -11], [-1.5, -6.5]], inner = [[-7.8, -4], [-7.4, -8.6], [-4.2, -6.3]]
  return [
    { d: poly(ear) + ' ' + poly(mirror(ear)), fill: c },
    { d: poly(inner) + ' ' + poly(mirror(inner)), fill: '#F7B6C4' },
    { d: ell(0, 1, 9.5, 8), fill: c },
    { d: ell(-6, 3.6, 1.6, 1) + ' ' + ell(6, 3.6, 1.6, 1), fill: '#F7B6C4' },
    { d: ell(-3.8, 0, 1.2) + ' ' + ell(3.8, 0, 1.2), fill: DARK },
    { d: 'M-1.1 2.6 L1.1 2.6 L0 3.9 Z', fill: '#E8799A' },
  ]
}
function dog(c, earC) {
  const ear = 'M-6 -6.5 C-13.5 -9 -14.5 3 -10.5 5.5 C-8.5 2.5 -7.5 -2 -6 -6.5 Z', ear2 = 'M6 -6.5 C13.5 -9 14.5 3 10.5 5.5 C8.5 2.5 7.5 -2 6 -6.5 Z'
  return [
    { d: ell(0, 0, 9, 8.5), fill: c },
    { d: ear + ' ' + ear2, fill: earC },
    { d: ell(0, 3.6, 4.2, 3.2), fill: '#FFF4E6' },
    { d: 'M-1 5 L1 5 L1 6.6 Q0 7.6 -1 6.6 Z', fill: '#E8799A' },
    { d: ell(0, 2.4, 1.6, 1.1) + ' ' + ell(-3.5, -1.5, 1.1) + ' ' + ell(3.5, -1.5, 1.1), fill: DARK },
  ]
}
function sun() {
  let rays = ''
  for (let i = 0; i < 8; i++) {
    const a = (i * 45 * Math.PI) / 180, s = Math.sin(a), k = Math.cos(a)
    const tip = [13 * s, -13 * k], b1 = [8.5 * s + 2.2 * k, -8.5 * k + 2.2 * s], b2 = [8.5 * s - 2.2 * k, -8.5 * k - 2.2 * s]
    rays += `M${r(tip[0])} ${r(tip[1])} L${r(b1[0])} ${r(b1[1])} L${r(b2[0])} ${r(b2[1])} Z `
  }
  return [
    { d: rays.trim(), fill: '#F2A93B' },
    { d: ell(0, 0, 7.5), fill: '#F7C948' },
    { d: ell(-4.6, 1.8, 1.2, 0.8) + ' ' + ell(4.6, 1.8, 1.2, 0.8), fill: '#F59AA8' },
    { d: ell(-2.6, -1, 0.9) + ' ' + ell(2.6, -1, 0.9) + ' M-2.8 1.6 Q0 5 2.8 1.6 Q0 3.4 -2.8 1.6 Z', fill: '#7A4B12' },
  ]
}

// Cada fondo: clave, nombre y cuatro figuras por baldosa de 120 × 120 (x, y, giro, tamaño, capas).
const at = (x, y, rot, scale, layers) => ({ x, y, rot, scale, layers })
export const PATTERNS = [
  { key: 'hearts', label: 'Corazones', items: [at(22, 18, -12, 1, heart('#D23F63')), at(84, 40, 14, 0.7, heart('#E8799A')), at(46, 78, 8, 0.6, heart('#E8799A')), at(100, 96, -8, 0.9, heart('#D23F63'))] },
  { key: 'flowers', label: 'Flores', items: [at(24, 24, 0, 1, flower('#E08AA8')), at(86, 50, 20, 0.7, flower('#9B7BD4')), at(40, 88, 0, 0.65, flower('#6FB7A0')), at(100, 102, 30, 0.85, flower('#E08AA8'))] },
  { key: 'stars', label: 'Estrellas', items: [at(20, 22, 0, 1, star('#E5B93C')), at(82, 40, 15, 0.65, star('#7A9BD4')), at(48, 84, -12, 0.8, star('#7A9BD4')), at(102, 100, 8, 0.95, star('#E5B93C'))] },
  { key: 'cats', label: 'Gatitos', items: [at(26, 26, -8, 1.05, cat('#F4A860')), at(88, 50, 10, 0.8, cat('#B9B4C7')), at(38, 92, 6, 0.5, heart('#E8799A')), at(96, 104, -6, 0.9, cat('#F7D9A8'))] },
  { key: 'dogs', label: 'Perritos', items: [at(26, 26, 8, 1.05, dog('#E2B07A', '#A9744B')), at(88, 50, -10, 0.8, dog('#F3E3CE', '#C9A27C')), at(40, 90, 0, 0.5, star('#E5B93C')), at(96, 104, 6, 0.9, dog('#C9A27C', '#8A5E3C'))] },
  { key: 'suns', label: 'Solecitos', items: [at(26, 26, 0, 1.05, sun()), at(88, 52, 18, 0.75, sun()), at(40, 92, 0, 0.5, heart('#F59AA8')), at(98, 104, -12, 0.9, sun())] },
]

function svg(p, alpha) {
  const g = p.items.map((it) => `<g transform='translate(${it.x} ${it.y}) rotate(${it.rot}) scale(${it.scale})'>${it.layers.map((l) => `<path fill='${l.fill}' d='${l.d}'/>`).join('')}</g>`).join('')
  const s = `<svg xmlns='http://www.w3.org/2000/svg' width='120' height='120' viewBox='0 0 120 120'><g opacity='${alpha}'>${g}</g></svg>`
  return `url("data:image/svg+xml,${s.replace(/</g, '%3C').replace(/>/g, '%3E').replace(/#/g, '%23')}")`
}

const LIGHT = 0.6, DARK_A = 0.42, CARD = 76
let css = `/* GENERADO por scripts/gen-wallpapers.mjs — no editar a mano. */
html[data-wallpaper]:not([data-wallpaper='none']) .page-body { background-size: 120px 120px; }
/* Con fondo decorativo las tarjetas son ligeramente translúcidas para que el dibujo se vea en toda la pantalla. */
html[data-wallpaper]:not([data-wallpaper='none']) .page-body .card { background: color-mix(in srgb, var(--surface) ${CARD}%, transparent); }
.wp-options { display: grid; grid-template-columns: repeat(4, 1fr); gap: 8px; }
.wp-preview { height: 68px; border-radius: 14px; border: 2px solid var(--line); background-color: var(--bg); background-size: 64px 64px; cursor: pointer; padding: 0 0 4px; display: flex; align-items: flex-end; justify-content: center; font-size: 12.5px; font-weight: 700; color: var(--text); }
.wp-preview.on { border-color: var(--primary); box-shadow: 0 0 0 2px var(--primary); }
.wp-preview span { background: var(--bg); border-radius: 8px; padding: 1px 6px; }
@media print { .page-body { background-image: none !important; } }
`
for (const p of PATTERNS) {
  css += `html[data-wallpaper='${p.key}'] .page-body { background-image: ${svg(p, LIGHT)}; }\n`
  css += `html[data-theme='dark'][data-wallpaper='${p.key}'] .page-body { background-image: ${svg(p, DARK_A)}; }\n`
  css += `.wp-preview.${p.key} { background-image: ${svg(p, 0.95)}; }\n`
}
fs.writeFileSync(path.join(here, '../src/styles/wallpapers.css'), css)

const kt = `// GENERADO por web/scripts/gen-wallpapers.mjs — no editar a mano.
package app.savia.ui.components

/** Una capa de una figura: trazo SVG y color (ARGB). */
internal class WpLayer(val d: String, val color: Long)

/** Una figura dentro de la baldosa de 120 × 120: posición, giro, tamaño y capas. */
internal class WpItem(val x: Float, val y: Float, val rot: Float, val scale: Float, val layers: List<WpLayer>)

/** Intensidad del dibujo sobre el fondo de la pantalla (claro / oscuro) y opacidad de las tarjetas encima. */
internal const val WP_ALPHA_LIGHT = ${LIGHT}f
internal const val WP_ALPHA_DARK = ${DARK_A}f
internal const val WP_CARD_ALPHA = ${CARD / 100}f

/** Fondos decorativos disponibles: clave guardada en ajustes y nombre visible. */
val WALLPAPERS: List<Pair<String, String>> = listOf(
    "none" to "Liso",
${PATTERNS.map((p) => `    "${p.key}" to "${p.label}",`).join('\n')}
)

internal val WALLPAPER_TILES: Map<String, List<WpItem>> = mapOf(
${PATTERNS.map((p) => `    "${p.key}" to listOf(\n${p.items.map((it) => `        WpItem(${it.x}f, ${it.y}f, ${it.rot}f, ${it.scale}f, listOf(\n${it.layers.map((l) => `            WpLayer("${l.d}", 0xFF${l.fill.slice(1)}),`).join('\n')}\n        )),`).join('\n')}\n    ),`).join('\n')}
)
`
fs.writeFileSync(path.join(here, '../../app/src/main/java/app/savia/ui/components/WallpaperData.kt'), kt)
console.log('fondos:', PATTERNS.map((p) => p.key).join(', '))
