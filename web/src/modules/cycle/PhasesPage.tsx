import { useMemo, useRef, useState, type PointerEvent } from 'react'
import { ChevronDown, ChevronUp } from 'lucide-react'
import { useActive } from '../../data/profiles'
import { usePref } from '../../data/prefs'
import { Button, Card, InfoNote, Page } from '../../ui'
import { PeopleOnly, useCycleState } from './common'
import { FAQ, PHASES, hormonesAt, isFertileDay, phaseInfo, phaseLayout, phaseOfDay, sceneAt, type PhaseLayout } from './phases'
import './phases.css'

const HORMONES = [
  ['estrogen', 'Estrógeno', 'var(--period)'],
  ['progesterone', 'Progesterona', 'var(--warn)'],
  ['lh', 'LH', 'var(--ovulation)'],
  ['fsh', 'FSH', 'var(--fertile)'],
] as const

/** Guía interactiva "Conoce tu ciclo" (ruta /ciclo/fases). */
export function PhasesPage() {
  const { isPet } = useActive()
  const state = useCycleState()
  const [prefCycle] = usePref('cycleLength')
  const [prefPeriod] = usePref('periodLength')
  const [luteal] = usePref('lutealLength')
  const a = state.analysis
  const layout = useMemo(
    () => phaseLayout(a.hasData ? a.cycleLength : prefCycle, a.hasData ? a.periodLength : prefPeriod, luteal),
    [a.hasData, a.cycleLength, a.periodLength, prefCycle, prefPeriod, luteal],
  )
  const todayDay = state.status.cycleDay !== null && state.status.cycleDay <= layout.cycleLength ? state.status.cycleDay : null
  const [picked, setPicked] = useState<number | null>(null)
  const day = Math.min(layout.cycleLength, picked ?? todayDay ?? 1)
  const [open, setOpen] = useState<number | null>(null)
  if (isPet) return <PeopleOnly title="Conoce tu ciclo" />

  const key = phaseOfDay(layout, day)
  const info = phaseInfo(key)
  const [from, to] = layout.ranges[key]
  const fert = key === 'ovulacion' ? 3 : isFertileDay(layout, day) ? 2 : key === 'menstrual' || key === 'folicular' ? 1 : 0
  return (
    <Page title="Conoce tu ciclo" subtitle="Qué pasa en cada fase">
      <Card>
        <p className="muted">
          El ciclo menstrual tiene cuatro momentos. Desliza sobre la gráfica o toca una fase para ver qué ocurre en el cuerpo cada día.
          {a.hasData ? ` Está ajustada a tu ciclo de ${layout.cycleLength} días.` : ` Se muestra un ciclo típico de ${layout.cycleLength} días.`}
        </p>
        <div className="ph-tabs" role="tablist">
          {PHASES.map((p) => (
            <button key={p.key} role="tab" aria-selected={p.key === key} className={p.key === key ? 'on' : ''} style={p.key === key ? { background: p.color } : undefined}
              onClick={() => setPicked(Math.round((layout.ranges[p.key][0] + layout.ranges[p.key][1]) / 2))}>
              <i style={{ background: p.key === key ? '#fff' : p.color }} />{shortName(p.name)}
            </button>
          ))}
        </div>
        <HormoneChart layout={layout} day={day} today={todayDay} onPick={setPicked} />
        <div className="legend">{HORMONES.map(([, label, color]) => <span key={label}><i style={{ background: color }} />{label}</span>)}</div>
        <input type="range" min={1} max={layout.cycleLength} step={1} value={day} aria-label="Día del ciclo" onChange={(e) => setPicked(Number(e.target.value))} style={{ accentColor: info.color }} />
        <div className="row">
          <div className="ph-day grow"><b data-testid="ph-day">Día {day}</b><span className="muted">{day === todayDay ? 'hoy' : `de ${layout.cycleLength}`}</span></div>
          {todayDay !== null && day !== todayDay && <Button small variant="tonal" onClick={() => setPicked(null)}>Ir a hoy (día {todayDay})</Button>}
        </div>
      </Card>

      <Card>
        <div className="small" style={{ color: info.color, fontWeight: 700 }}>Días {from}{to > from ? ` a ${to}` : ''} · {info.tagline}</div>
        <h2 data-testid="ph-name" style={{ fontSize: 24, fontWeight: 800 }}>{info.name}</h2>
        <Scene layout={layout} day={day} />
        <div className="ph-h">Qué pasa en el cuerpo</div>
        <ul className="ph-list">{info.body.map((t) => <li key={t}>{t}</li>)}</ul>
        <div className="ph-h">Las hormonas</div>
        <p className="muted">{info.hormones}</p>
        <div className="ph-h">Cómo puedes sentirte</div>
        <ul className="ph-list">{info.feel.map((t) => <li key={t}>{t}</li>)}</ul>
        <div className="ph-h">Qué puede ayudar</div>
        <ul className="ph-list">{info.tips.map((t) => <li key={t}>{t}</li>)}</ul>
        <div className="ph-h">Posibilidad de embarazo</div>
        <div className="ph-meter" aria-hidden>{[0, 1, 2].map((i) => <i key={i} style={i < fert ? { background: 'var(--fertile)' } : undefined} />)}</div>
        <p className="muted">{info.fertility}</p>
      </Card>

      <Card title="Preguntas frecuentes">
        <div>
          {FAQ.map(([q, ans], i) => (
            <div key={q} className="ph-faq">
              <button aria-expanded={open === i} onClick={() => setOpen(open === i ? null : i)}>
                <span className="grow">{q}</span>{open === i ? <ChevronUp size={20} /> : <ChevronDown size={20} />}
              </button>
              {open === i && <p>{ans}</p>}
            </div>
          ))}
        </div>
      </Card>
      <InfoNote>Las curvas y los días son ilustrativos: cada cuerpo es distinto y un mismo cuerpo cambia de un ciclo a otro. Esta guía es educativa y no sustituye una consulta médica; las estimaciones no sirven como método anticonceptivo.</InfoNote>
    </Page>
  )
}

function HormoneChart(props: { layout: PhaseLayout; day: number; today: number | null; onPick: (d: number) => void }) {
  const { layout: l, day } = props
  const W = 360, H = 170, L = 8, R = 8, T = 22, B = 20
  const w = W - L - R, h = H - T - B
  const ref = useRef<SVGSVGElement>(null)
  const x = (d: number) => L + ((d - 0.5) / l.cycleLength) * w
  const y = (v: number) => T + (1 - v) * h
  const paths = useMemo(() => HORMONES.map(([k]) => {
    let d = ''
    for (let s = 1; s <= l.cycleLength; s += 0.25) d += `${d ? 'L' : 'M'}${x(s).toFixed(1)} ${y(hormonesAt(l, s)[k]).toFixed(1)}`
    return d
  }), [l]) // eslint-disable-line react-hooks/exhaustive-deps
  const pick = (e: PointerEvent<SVGSVGElement>) => {
    const r = ref.current?.getBoundingClientRect(); if (!r) return
    const px = ((e.clientX - r.left) / r.width) * W
    props.onPick(Math.min(l.cycleLength, Math.max(1, Math.round(((px - L) / w) * l.cycleLength + 0.5))))
  }
  return (
    <svg ref={ref} className="ph-chart" viewBox={`0 0 ${W} ${H}`} role="img" aria-label="Hormonas a lo largo del ciclo"
      onPointerDown={pick} onPointerMove={(e) => (e.pointerType === 'mouse' ? e.buttons === 1 && pick(e) : pick(e))}>
      {PHASES.map((p) => {
        const [a, b] = l.ranges[p.key]
        const x0 = x(a - 0.5), x1 = x(b + 0.5)
        return (
          <g key={p.key}>
            <rect x={x0} y={T} width={x1 - x0} height={h} fill={p.color} opacity={0.13} />
            <rect x={x0 + 1} y={T - 6} width={x1 - x0 - 2} height={4} rx={2} fill={p.color} />
            {x1 - x0 > 46 && <text x={(x0 + x1) / 2} y={T - 10} fontSize={9.5} fontWeight={700} textAnchor="middle" fill="var(--muted)">{shortName(p.name)}</text>}
          </g>
        )
      })}
      {paths.map((d, i) => <path key={i} d={d} fill="none" stroke={HORMONES[i][2]} strokeWidth={2.3} strokeLinecap="round" strokeLinejoin="round" />)}
      {[1, l.ranges.folicular[0], l.ovulationDay, l.ranges.lutea[0], l.cycleLength].map((d, i) => <text key={i} x={x(d)} y={H - 5} fontSize={10} textAnchor="middle" fill="var(--muted)">{d}</text>)}
      {props.today !== null && <circle cx={x(props.today)} cy={H - B + 3} r={3} fill="var(--text)" />}
      <line x1={x(day)} x2={x(day)} y1={T - 2} y2={T + h} stroke="var(--text)" strokeWidth={1.6} />
      <circle cx={x(day)} cy={T - 2} r={5} fill="var(--text)" />
    </svg>
  )
}

/** Ilustración: el ovario (folículo, óvulo, cuerpo lúteo) y el endometrio del útero ese día. */
function Scene(props: { layout: PhaseLayout; day: number }) {
  const s = sceneAt(props.layout, props.day)
  const liningH = 6 + s.lining * 26
  const eggX = 118 + s.eggTravel * 96, eggY = 46 - Math.sin(Math.min(1, s.eggTravel) * Math.PI) * 22
  return (
    <svg className="ph-scene" viewBox="0 0 360 150" role="img" aria-label="Ilustración del ovario y el útero">
      {/* ovario */}
      <ellipse cx="74" cy="74" rx="56" ry="42" fill="var(--period-soft)" stroke="var(--period)" strokeWidth="1.5" />
      {[[40, 92, 5], [58, 104, 4], [100, 98, 5], [108, 62, 4]].map(([cx, cy, r], i) => <circle key={i} cx={cx} cy={cy} r={r} fill="var(--surface)" stroke="var(--period)" strokeWidth="1" opacity="0.8" />)}
      {s.follicle > 0 && (
        <g>
          <circle cx="72" cy="66" r={6 + s.follicle * 20} fill="var(--fertile-soft)" stroke="var(--fertile)" strokeWidth="1.5" />
          <circle cx={72 + s.follicle * 8} cy={66 - s.follicle * 6} r="4.5" fill="var(--ovulation)" />
        </g>
      )}
      {s.corpus > 0 && s.follicle === 0 && <circle cx="72" cy="66" r={8 + s.corpus * 16} fill="var(--warn)" opacity={0.35 + s.corpus * 0.5} stroke="var(--warn)" strokeWidth="1.5" />}
      <text x="74" y="136" fontSize="11" fontWeight="700" textAnchor="middle" fill="var(--muted)">Ovario</text>
      <text x="74" y="16" fontSize="10.5" textAnchor="middle" fill="var(--muted)">{s.follicle > 0 ? (s.follicle > 0.8 ? 'Folículo maduro' : 'Folículo creciendo') : s.corpus > 0.5 ? 'Cuerpo lúteo' : 'Cuerpo lúteo reabsorbiéndose'}</text>
      {/* trompa y óvulo viajando */}
      <path d="M128 60 C160 20 200 20 228 52" fill="none" stroke="var(--body-stroke)" strokeWidth="7" strokeLinecap="round" opacity="0.45" />
      {s.eggTravel > 0 && s.eggTravel < 1 && <g><circle cx={eggX} cy={eggY} r="6" fill="var(--ovulation)" /><text x={eggX} y={eggY - 10} fontSize="10" textAnchor="middle" fill="var(--ovulation)" fontWeight="700">Óvulo</text></g>}
      {/* útero: pared y endometrio */}
      <path d="M228 34 Q286 24 344 34 L330 110 Q286 128 242 110 Z" fill="var(--period-soft)" stroke="var(--period)" strokeWidth="1.5" />
      <path d={`M246 46 Q286 38 326 46 L${318 - liningH * 0.25} ${56 + liningH} Q286 ${62 + liningH} ${254 + liningH * 0.25} ${56 + liningH} Z`} fill="var(--period)" opacity={0.35 + s.lining * 0.5} />
      {s.shedding && [270, 286, 302].map((cx, i) => <path key={i} d={`M${cx} ${116 + i % 2 * 5} q-4 7 0 10 q4 -3 0 -10`} fill="var(--period)" />)}
      <text x="286" y="146" fontSize="11" fontWeight="700" textAnchor="middle" fill="var(--muted)">Útero</text>
      <text x="286" y="16" fontSize="10.5" textAnchor="middle" fill="var(--muted)">{s.shedding ? 'El endometrio se desprende' : s.lining > 0.85 ? 'Endometrio grueso y listo' : 'Endometrio engrosándose'}</text>
    </svg>
  )
}

/** «Fase lútea» → «Lútea». */
function shortName(name: string): string {
  const n = name.replace('Fase ', '')
  return n.charAt(0).toUpperCase() + n.slice(1)
}
