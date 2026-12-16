package app.savia.cycle

import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

// Guía de las fases del ciclo (misma lógica y textos que phases.ts en la versión web).
// Contenido educativo general: cada cuerpo es distinto y las fechas son estimaciones.

enum class PhaseKey { MENSTRUAL, FOLICULAR, OVULACION, LUTEA }

data class PhaseInfo(
    val key: PhaseKey,
    val name: String,
    /** Nombre corto para pestañas y gráfica. */
    val shortName: String,
    /** Frase corta que la resume. */
    val tagline: String,
    /** Qué pasa en el cuerpo. */
    val body: List<String>,
    /** Cómo puedes sentirte. */
    val feel: List<String>,
    /** Qué puede ayudar. */
    val tips: List<String>,
    /** Posibilidad de embarazo en esta fase. */
    val fertility: String,
    /** Qué hacen las hormonas. */
    val hormones: String,
)

data class PhaseLayout(
    val cycleLength: Int,
    val periodLength: Int,
    /** Día estimado de ovulación (1 = primer día del periodo). */
    val ovulationDay: Int,
    /** Ventana fértil, inclusive. */
    val fertile: IntRange,
    /** Rango de días de cada fase, inclusive. */
    val ranges: Map<PhaseKey, IntRange>,
) {
    fun range(key: PhaseKey): IntRange = ranges.getValue(key)
}

/** Niveles relativos (0..1). Curvas ilustrativas, no mediciones. */
data class Hormones(val estrogen: Double, val progesterone: Double, val lh: Double, val fsh: Double)

/** Qué se ve en el ovario y el útero un día dado (para la ilustración). */
data class PhaseScene(
    /** Tamaño del folículo que madura (0..1). */
    val follicle: Double,
    /** El óvulo ya salió y viaja por la trompa (0 = no, 0..1 = avance del viaje). */
    val eggTravel: Double,
    /** Cuerpo lúteo (0..1; se va reabsorbiendo). */
    val corpus: Double,
    /** Grosor del endometrio (0..1). */
    val lining: Double,
    /** Hay sangrado. */
    val shedding: Boolean,
)

object PhaseGuide {
    val PHASES: List<PhaseInfo> = listOf(
        PhaseInfo(
            key = PhaseKey.MENSTRUAL, name = "Menstruación", shortName = "Menstruación", tagline = "El ciclo empieza de nuevo",
            body = listOf(
                "Como no hubo embarazo, el revestimiento del útero (endometrio) se desprende y sale como sangrado. Suele durar de 3 a 7 días.",
                "El primer día de sangrado es el día 1 del ciclo.",
                "Mientras tanto, en los ovarios ya empiezan a madurar varios folículos nuevos.",
            ),
            feel = listOf(
                "Cólicos en el vientre o la espalda baja",
                "Cansancio y ganas de descansar",
                "Al avanzar los días, el ánimo y la energía suelen ir subiendo",
            ),
            tips = listOf(
                "Calor local (bolsa o compresa tibia) para los cólicos",
                "Movimiento suave: caminar o estirar",
                "Hidratarte y comer alimentos con hierro (frijoles, lentejas, carne, espinacas)",
            ),
            fertility = "Baja, pero no nula: con ciclos cortos puede haber embarazo por relaciones al final del periodo.",
            hormones = "Estrógeno y progesterona están en su punto más bajo. Esa caída es la que provoca el sangrado.",
        ),
        PhaseInfo(
            key = PhaseKey.FOLICULAR, name = "Fase folicular", shortName = "Folicular", tagline = "El cuerpo se prepara",
            body = listOf(
                "Un folículo del ovario toma la delantera y crece: dentro lleva el óvulo que se liberará.",
                "Ese folículo produce cada vez más estrógeno, y el endometrio vuelve a engrosarse.",
                "En sentido estricto, la fase folicular empieza el día 1 (incluye la menstruación); aquí se muestra la parte posterior al sangrado.",
            ),
            feel = listOf(
                "Más energía y mejor ánimo",
                "Piel más limpia",
                "El flujo cervical pasa de seco a cremoso",
            ),
            tips = listOf(
                "Buen momento para entrenamientos más intensos",
                "Aprovecha la energía para planes y proyectos",
            ),
            fertility = "Va en aumento conforme se acerca la ovulación: los espermatozoides pueden sobrevivir hasta 5 días.",
            hormones = "El estrógeno sube de forma constante. La FSH ayuda a madurar los folículos.",
        ),
        PhaseInfo(
            key = PhaseKey.OVULACION, name = "Ovulación", shortName = "Ovulación", tagline = "Se libera el óvulo",
            body = listOf(
                "Un pico de la hormona LH hace que el folículo se abra y libere el óvulo.",
                "El óvulo viaja por la trompa de Falopio y vive entre 12 y 24 horas.",
                "Ocurre unos 14 días ANTES del siguiente periodo, no necesariamente a la mitad del ciclo.",
            ),
            feel = listOf(
                "Flujo transparente y elástico, como clara de huevo",
                "A veces una punzada en un costado del vientre",
                "Más deseo sexual y energía",
                "La temperatura basal sube ligeramente después",
            ),
            tips = listOf(
                "Si buscas embarazo, estos son los días clave",
                "Si no lo buscas, recuerda que la app solo estima: no sirve como anticonceptivo",
            ),
            fertility = "La más alta del ciclo. La ventana fértil abarca los 5 días previos y el día de la ovulación.",
            hormones = "El estrógeno llega a su máximo y dispara el pico de LH. Justo después empieza a subir la progesterona.",
        ),
        PhaseInfo(
            key = PhaseKey.LUTEA, name = "Fase lútea", shortName = "Lútea", tagline = "La espera",
            body = listOf(
                "El folículo vacío se convierte en el cuerpo lúteo, una glándula temporal que produce progesterona.",
                "La progesterona mantiene el endometrio grueso y listo por si llega un óvulo fecundado.",
                "Si no hay embarazo, el cuerpo lúteo se reabsorbe, las hormonas caen y comienza un nuevo periodo. Dura entre 12 y 14 días y es la parte más constante del ciclo.",
            ),
            feel = listOf(
                "Sensibilidad en los senos e hinchazón",
                "Antojos y más apetito",
                "En los últimos días: cansancio, irritabilidad o tristeza (síndrome premenstrual)",
                "Flujo más espeso o escaso",
            ),
            tips = listOf(
                "Dormir bien y bajar un poco la cafeína y la sal",
                "Ejercicio moderado: ayuda con el ánimo y la hinchazón",
                "Si el malestar premenstrual te impide hacer tu vida normal, vale la pena consultarlo",
            ),
            fertility = "Baja una vez que pasó la ovulación.",
            hormones = "Domina la progesterona, con un segundo aumento menor de estrógeno. Al final ambas caen.",
        ),
    )

    fun info(key: PhaseKey): PhaseInfo = PHASES.first { it.key == key }

    /** Reparte un ciclo en fases según su duración, la del periodo y la de la fase lútea. */
    fun layout(cycleLength: Int, periodLength: Int, lutealLength: Int): PhaseLayout {
        val l = cycleLength.coerceIn(15, 60)
        val p = min(l - 8, max(1, periodLength))
        val ov = min(l - 3, max(p + 3, l - lutealLength))
        return PhaseLayout(
            cycleLength = l, periodLength = p, ovulationDay = ov, fertile = max(1, ov - 5)..(ov + 1),
            ranges = mapOf(
                PhaseKey.MENSTRUAL to 1..p,
                PhaseKey.FOLICULAR to (p + 1)..(ov - 2),
                PhaseKey.OVULACION to (ov - 1)..(ov + 1),
                PhaseKey.LUTEA to (ov + 2)..l,
            ),
        )
    }

    fun phaseOfDay(l: PhaseLayout, day: Int): PhaseKey {
        val d = day.coerceIn(1, l.cycleLength)
        return PhaseKey.entries.firstOrNull { d in l.range(it) } ?: PhaseKey.LUTEA
    }

    fun isFertileDay(l: PhaseLayout, day: Int): Boolean = day in l.fertile

    /** Día central de una fase (a donde salta la pestaña). */
    fun middleDay(l: PhaseLayout, key: PhaseKey): Int = l.range(key).let { ((it.first + it.last) / 2.0).roundToInt() }

    /** Nivel de 0 a 3 para el medidor de posibilidad de embarazo. */
    fun fertilityLevel(l: PhaseLayout, day: Int): Int {
        val key = phaseOfDay(l, day)
        return when {
            key == PhaseKey.OVULACION -> 3
            isFertileDay(l, day) -> 2
            key == PhaseKey.MENSTRUAL || key == PhaseKey.FOLICULAR -> 1
            else -> 0
        }
    }

    private fun g(x: Double, mu: Double, sigma: Double): Double = exp(-((x - mu) * (x - mu)) / (2 * sigma * sigma))

    fun hormonesAt(l: PhaseLayout, day: Double): Hormones {
        val ov = l.ovulationDay.toDouble()
        val lut = l.cycleLength - ov
        return Hormones(
            estrogen = min(1.0, 0.12 + 0.8 * g(day, ov - 1, max(2.2, ov * 0.2)) + 0.38 * g(day, ov + lut * 0.5, lut * 0.26)),
            progesterone = min(1.0, 0.05 + 0.9 * g(day, ov + lut * 0.52, lut * 0.25)),
            lh = min(1.0, 0.1 + 0.88 * g(day, ov - 0.5, 1.05)),
            fsh = min(1.0, 0.16 + 0.14 * g(day, 3.0, 3.0) + 0.34 * g(day, ov - 0.5, 1.2)),
        )
    }

    fun sceneAt(l: PhaseLayout, day: Int): PhaseScene {
        val ov = l.ovulationDay
        val p = l.periodLength
        val len = l.cycleLength
        val d = day.coerceIn(1, len)
        if (d <= p) return PhaseScene(0.15 + 0.1 * (d.toDouble() / p), 0.0, 0.0, 0.75 - 0.6 * (d.toDouble() / p), true)
        if (d < ov) {
            val t = (d - p).toDouble() / max(1, ov - p)
            return PhaseScene(0.25 + 0.75 * t, 0.0, 0.0, 0.15 + 0.45 * t, false)
        }
        val t = (d - ov).toDouble() / max(1, len - ov)
        return PhaseScene(
            follicle = 0.0,
            eggTravel = min(1.0, 0.12 + t * 2.2),
            corpus = max(0.15, 1 - max(0.0, t - 0.55) * 1.9),
            lining = min(1.0, 0.6 + 0.4 * min(1.0, t * 2)),
            shedding = false,
        )
    }

    /** Preguntas frecuentes (pregunta a respuesta). */
    val FAQ: List<Pair<String, String>> = listOf(
        "¿Cuánto dura un ciclo normal?" to
            "Entre 21 y 35 días en personas adultas. Es normal que varíe unos días de un mes a otro. Se cuenta del primer día de un periodo al día anterior del siguiente.",
        "¿Por qué la ovulación no siempre es el día 14?" to
            "El día 14 solo aplica a ciclos de 28 días. Lo que se mantiene más o menos fijo es la fase lútea (unos 14 días): en un ciclo de 32 días la ovulación sería hacia el día 18.",
        "¿Qué es la ventana fértil?" to
            "Los días en que una relación sin protección puede terminar en embarazo: los 5 anteriores a la ovulación (lo que viven los espermatozoides) y el día de la ovulación. Savia la estima con tu historial; no es exacta.",
        "¿Qué es el síndrome premenstrual (SPM)?" to
            "Molestias físicas y emocionales en los días previos al periodo, por la caída de hormonas al final de la fase lútea: hinchazón, sensibilidad, antojos, irritabilidad. Desaparecen al llegar el periodo.",
        "¿Puedo saber cuándo ovulo?" to
            "Hay pistas: flujo como clara de huevo, una ligera subida de la temperatura basal al día siguiente y las pruebas de ovulación (detectan el pico de LH). Puedes registrar las tres en el día del calendario.",
        "¿Cuándo conviene consultar?" to
            "Si tus ciclos duran menos de 21 o más de 35 días de forma sostenida, el sangrado dura más de 7 días o es muy abundante, pasan más de 90 días sin periodo, hay sangrado entre periodos o el dolor te impide hacer tu vida normal.",
    )
}
