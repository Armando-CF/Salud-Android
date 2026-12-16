// Guía de las fases del ciclo (misma lógica y textos que PhaseGuide.kt en Android).
// Contenido educativo general: cada cuerpo es distinto y las fechas son estimaciones.

export type PhaseKey = 'menstrual' | 'folicular' | 'ovulacion' | 'lutea'

export interface PhaseInfo {
  key: PhaseKey
  name: string
  /** Frase corta que la resume. */
  tagline: string
  /** Variable CSS de color. */
  color: string
  /** Qué pasa en el cuerpo. */
  body: string[]
  /** Cómo puedes sentirte. */
  feel: string[]
  /** Qué puede ayudar. */
  tips: string[]
  /** Posibilidad de embarazo en esta fase. */
  fertility: string
  /** Qué hacen las hormonas. */
  hormones: string
}

export const PHASES: PhaseInfo[] = [
  {
    key: 'menstrual', name: 'Menstruación', tagline: 'El ciclo empieza de nuevo', color: 'var(--period)',
    body: [
      'Como no hubo embarazo, el revestimiento del útero (endometrio) se desprende y sale como sangrado. Suele durar de 3 a 7 días.',
      'El primer día de sangrado es el día 1 del ciclo.',
      'Mientras tanto, en los ovarios ya empiezan a madurar varios folículos nuevos.',
    ],
    feel: ['Cólicos en el vientre o la espalda baja', 'Cansancio y ganas de descansar', 'Al avanzar los días, el ánimo y la energía suelen ir subiendo'],
    tips: ['Calor local (bolsa o compresa tibia) para los cólicos', 'Movimiento suave: caminar o estirar', 'Hidratarte y comer alimentos con hierro (frijoles, lentejas, carne, espinacas)'],
    fertility: 'Baja, pero no nula: con ciclos cortos puede haber embarazo por relaciones al final del periodo.',
    hormones: 'Estrógeno y progesterona están en su punto más bajo. Esa caída es la que provoca el sangrado.',
  },
  {
    key: 'folicular', name: 'Fase folicular', tagline: 'El cuerpo se prepara', color: 'var(--good)',
    body: [
      'Un folículo del ovario toma la delantera y crece: dentro lleva el óvulo que se liberará.',
      'Ese folículo produce cada vez más estrógeno, y el endometrio vuelve a engrosarse.',
      'En sentido estricto, la fase folicular empieza el día 1 (incluye la menstruación); aquí se muestra la parte posterior al sangrado.',
    ],
    feel: ['Más energía y mejor ánimo', 'Piel más limpia', 'El flujo cervical pasa de seco a cremoso'],
    tips: ['Buen momento para entrenamientos más intensos', 'Aprovecha la energía para planes y proyectos'],
    fertility: 'Va en aumento conforme se acerca la ovulación: los espermatozoides pueden sobrevivir hasta 5 días.',
    hormones: 'El estrógeno sube de forma constante. La FSH ayuda a madurar los folículos.',
  },
  {
    key: 'ovulacion', name: 'Ovulación', tagline: 'Se libera el óvulo', color: 'var(--ovulation)',
    body: [
      'Un pico de la hormona LH hace que el folículo se abra y libere el óvulo.',
      'El óvulo viaja por la trompa de Falopio y vive entre 12 y 24 horas.',
      'Ocurre unos 14 días ANTES del siguiente periodo, no necesariamente a la mitad del ciclo.',
    ],
    feel: ['Flujo transparente y elástico, como clara de huevo', 'A veces una punzada en un costado del vientre', 'Más deseo sexual y energía', 'La temperatura basal sube ligeramente después'],
    tips: ['Si buscas embarazo, estos son los días clave', 'Si no lo buscas, recuerda que la app solo estima: no sirve como anticonceptivo'],
    fertility: 'La más alta del ciclo. La ventana fértil abarca los 5 días previos y el día de la ovulación.',
    hormones: 'El estrógeno llega a su máximo y dispara el pico de LH. Justo después empieza a subir la progesterona.',
  },
  {
    key: 'lutea', name: 'Fase lútea', tagline: 'La espera', color: 'var(--warn)',
    body: [
      'El folículo vacío se convierte en el cuerpo lúteo, una glándula temporal que produce progesterona.',
      'La progesterona mantiene el endometrio grueso y listo por si llega un óvulo fecundado.',
      'Si no hay embarazo, el cuerpo lúteo se reabsorbe, las hormonas caen y comienza un nuevo periodo. Dura entre 12 y 14 días y es la parte más constante del ciclo.',
    ],
    feel: ['Sensibilidad en los senos e hinchazón', 'Antojos y más apetito', 'En los últimos días: cansancio, irritabilidad o tristeza (síndrome premenstrual)', 'Flujo más espeso o escaso'],
    tips: ['Dormir bien y bajar un poco la cafeína y la sal', 'Ejercicio moderado: ayuda con el ánimo y la hinchazón', 'Si el malestar premenstrual te impide hacer tu vida normal, vale la pena consultarlo'],
    fertility: 'Baja una vez que pasó la ovulación.',
    hormones: 'Domina la progesterona, con un segundo aumento menor de estrógeno. Al final ambas caen.',
  },
]

export const phaseInfo = (key: PhaseKey): PhaseInfo => PHASES.find((p) => p.key === key)!

export interface PhaseLayout {
  cycleLength: number
  periodLength: number
  /** Día estimado de ovulación (1 = primer día del periodo). */
  ovulationDay: number
  /** Ventana fértil [desde, hasta], inclusive. */
  fertile: [number, number]
  /** Rango [desde, hasta] de cada fase, inclusive. */
  ranges: Record<PhaseKey, [number, number]>
}

/** Reparte un ciclo en fases según su duración, la del periodo y la de la fase lútea. */
export function phaseLayout(cycleLength: number, periodLength: number, lutealLength: number): PhaseLayout {
  const L = Math.min(60, Math.max(15, Math.round(cycleLength)))
  const P = Math.min(L - 8, Math.max(1, Math.round(periodLength)))
  const ov = Math.min(L - 3, Math.max(P + 3, L - Math.round(lutealLength)))
  return {
    cycleLength: L, periodLength: P, ovulationDay: ov, fertile: [Math.max(1, ov - 5), ov + 1],
    ranges: { menstrual: [1, P], folicular: [P + 1, ov - 2], ovulacion: [ov - 1, ov + 1], lutea: [ov + 2, L] },
  }
}

export function phaseOfDay(l: PhaseLayout, day: number): PhaseKey {
  const d = Math.min(l.cycleLength, Math.max(1, day))
  return (['menstrual', 'folicular', 'ovulacion', 'lutea'] as PhaseKey[]).find((k) => d >= l.ranges[k][0] && d <= l.ranges[k][1]) ?? 'lutea'
}

export const isFertileDay = (l: PhaseLayout, day: number): boolean => day >= l.fertile[0] && day <= l.fertile[1]

const g = (x: number, mu: number, sigma: number): number => Math.exp(-((x - mu) ** 2) / (2 * sigma * sigma))

export interface Hormones { estrogen: number; progesterone: number; lh: number; fsh: number }

/** Niveles relativos (0..1) de cada hormona en un día del ciclo. Curvas ilustrativas, no mediciones. */
export function hormonesAt(l: PhaseLayout, day: number): Hormones {
  const ov = l.ovulationDay
  const lut = l.cycleLength - ov
  return {
    estrogen: Math.min(1, 0.12 + 0.8 * g(day, ov - 1, Math.max(2.2, ov * 0.2)) + 0.38 * g(day, ov + lut * 0.5, lut * 0.26)),
    progesterone: Math.min(1, 0.05 + 0.9 * g(day, ov + lut * 0.52, lut * 0.25)),
    lh: Math.min(1, 0.1 + 0.88 * g(day, ov - 0.5, 1.05)),
    fsh: Math.min(1, 0.16 + 0.14 * g(day, 3, 3) + 0.34 * g(day, ov - 0.5, 1.2)),
  }
}

export interface Scene {
  /** Tamaño del folículo que madura (0..1). */
  follicle: number
  /** El óvulo ya salió y viaja por la trompa (0 = no, 0..1 = avance del viaje). */
  eggTravel: number
  /** Cuerpo lúteo (0..1; se va reabsorbiendo). */
  corpus: number
  /** Grosor del endometrio (0..1). */
  lining: number
  /** Hay sangrado. */
  shedding: boolean
}

/** Qué se ve en el ovario y el útero un día dado (para la ilustración). */
export function sceneAt(l: PhaseLayout, day: number): Scene {
  const ov = l.ovulationDay, P = l.periodLength, L = l.cycleLength
  const d = Math.min(L, Math.max(1, day))
  if (d <= P) return { follicle: 0.15 + 0.1 * (d / P), eggTravel: 0, corpus: 0, lining: 0.75 - 0.6 * (d / P), shedding: true }
  if (d < ov) {
    const t = (d - P) / Math.max(1, ov - P)
    return { follicle: 0.25 + 0.75 * t, eggTravel: 0, corpus: 0, lining: 0.15 + 0.45 * t, shedding: false }
  }
  const t = (d - ov) / Math.max(1, L - ov)
  return { follicle: 0, eggTravel: Math.min(1, 0.12 + t * 2.2), corpus: Math.max(0.15, 1 - Math.max(0, t - 0.55) * 1.9), lining: Math.min(1, 0.6 + 0.4 * Math.min(1, t * 2)), shedding: false }
}

/** Preguntas frecuentes. */
export const FAQ: readonly (readonly [q: string, a: string])[] = [
  ['¿Cuánto dura un ciclo normal?', 'Entre 21 y 35 días en personas adultas. Es normal que varíe unos días de un mes a otro. Se cuenta del primer día de un periodo al día anterior del siguiente.'],
  ['¿Por qué la ovulación no siempre es el día 14?', 'El día 14 solo aplica a ciclos de 28 días. Lo que se mantiene más o menos fijo es la fase lútea (unos 14 días): en un ciclo de 32 días la ovulación sería hacia el día 18.'],
  ['¿Qué es la ventana fértil?', 'Los días en que una relación sin protección puede terminar en embarazo: los 5 anteriores a la ovulación (lo que viven los espermatozoides) y el día de la ovulación. Savia la estima con tu historial; no es exacta.'],
  ['¿Qué es el síndrome premenstrual (SPM)?', 'Molestias físicas y emocionales en los días previos al periodo, por la caída de hormonas al final de la fase lútea: hinchazón, sensibilidad, antojos, irritabilidad. Desaparecen al llegar el periodo.'],
  ['¿Puedo saber cuándo ovulo?', 'Hay pistas: flujo como clara de huevo, una ligera subida de la temperatura basal al día siguiente y las pruebas de ovulación (detectan el pico de LH). Puedes registrar las tres en el día del calendario.'],
  ['¿Cuándo conviene consultar?', 'Si tus ciclos duran menos de 21 o más de 35 días de forma sostenida, el sangrado dura más de 7 días o es muy abundante, pasan más de 90 días sin periodo, hay sangrado entre periodos o el dolor te impide hacer tu vida normal.'],
]
