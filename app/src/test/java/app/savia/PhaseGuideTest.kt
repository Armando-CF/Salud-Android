package app.savia

import app.savia.cycle.PhaseGuide
import app.savia.cycle.PhaseKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Guía de fases del ciclo: mismas comprobaciones que phases.test.ts en la versión web. */
class PhaseGuideTest {
    @Test
    fun `reparte un ciclo de 28 dias`() {
        val l = PhaseGuide.layout(28, 5, 14)
        assertEquals(14, l.ovulationDay)
        assertEquals(1..5, l.range(PhaseKey.MENSTRUAL))
        assertEquals(6..12, l.range(PhaseKey.FOLICULAR))
        assertEquals(13..15, l.range(PhaseKey.OVULACION))
        assertEquals(16..28, l.range(PhaseKey.LUTEA))
        assertEquals(9..15, l.fertile)
        assertEquals(PhaseKey.MENSTRUAL, PhaseGuide.phaseOfDay(l, 1))
        assertEquals(PhaseKey.FOLICULAR, PhaseGuide.phaseOfDay(l, 8))
        assertEquals(PhaseKey.OVULACION, PhaseGuide.phaseOfDay(l, 14))
        assertEquals(PhaseKey.LUTEA, PhaseGuide.phaseOfDay(l, 22))
        assertEquals(PhaseKey.LUTEA, PhaseGuide.phaseOfDay(l, 99))
        assertTrue(PhaseGuide.isFertileDay(l, 10))
        assertFalse(PhaseGuide.isFertileDay(l, 20))
        assertEquals(listOf(3, 9, 14, 22), PhaseKey.entries.map { PhaseGuide.middleDay(l, it) })
        assertEquals(listOf(1, 2, 3, 0), listOf(2, 10, 14, 22).map { PhaseGuide.fertilityLevel(l, it) })
    }

    @Test
    fun `en un ciclo largo la ovulacion se recorre, no la fase lutea`() {
        val l = PhaseGuide.layout(34, 5, 14)
        assertEquals(20, l.ovulationDay)
        assertEquals(22..34, l.range(PhaseKey.LUTEA))
    }

    @Test
    fun `todas las fases cubren el ciclo sin huecos, tambien en ciclos cortos`() {
        for ((len, p, lu) in listOf(Triple(21, 7, 14), Triple(15, 3, 14), Triple(28, 5, 14), Triple(45, 6, 12), Triple(60, 14, 18))) {
            val l = PhaseGuide.layout(len, p, lu)
            var next = 1
            for (ph in PhaseGuide.PHASES) {
                assertEquals(next, l.range(ph.key).first)
                assertTrue(l.range(ph.key).last >= next)
                next = l.range(ph.key).last + 1
            }
            assertEquals(l.cycleLength + 1, next)
        }
    }

    @Test
    fun `las hormonas siguen el patron conocido`() {
        val l = PhaseGuide.layout(28, 5, 14)
        fun at(d: Int) = PhaseGuide.hormonesAt(l, d.toDouble())
        assertTrue(at(13).lh > at(8).lh * 3)
        assertTrue(at(13).estrogen > at(3).estrogen)
        assertTrue(at(21).progesterone > 0.8)
        assertTrue(at(5).progesterone < 0.15)
        assertTrue(at(28).progesterone < at(21).progesterone)
        for (d in 1..28) for (v in at(d).let { listOf(it.estrogen, it.progesterone, it.lh, it.fsh) }) assertTrue(v in 0.0..1.0)
    }

    @Test
    fun `la ilustracion cambia con el dia`() {
        val l = PhaseGuide.layout(28, 5, 14)
        assertTrue(PhaseGuide.sceneAt(l, 2).shedding)
        assertTrue(PhaseGuide.sceneAt(l, 12).follicle > PhaseGuide.sceneAt(l, 7).follicle)
        assertTrue(PhaseGuide.sceneAt(l, 12).lining > PhaseGuide.sceneAt(l, 6).lining)
        assertTrue(PhaseGuide.sceneAt(l, 15).eggTravel > 0)
        assertTrue(PhaseGuide.sceneAt(l, 16).corpus > PhaseGuide.sceneAt(l, 27).corpus)
        assertEquals(1.0, PhaseGuide.sceneAt(l, 22).lining, 1e-9)
    }

    @Test
    fun `el contenido esta completo`() {
        assertEquals(4, PhaseGuide.PHASES.size)
        assertEquals(6, PhaseGuide.FAQ.size)
        assertEquals("Fase lútea", PhaseGuide.info(PhaseKey.LUTEA).name)
        for (p in PhaseGuide.PHASES) assertTrue(p.body.size >= 3 && p.feel.isNotEmpty() && p.tips.isNotEmpty())
    }
}
