import { describe, expect, it } from 'vitest'
import { PHASES, hormonesAt, isFertileDay, phaseLayout, phaseOfDay, sceneAt } from './phases'

describe('guía de fases del ciclo', () => {
  it('reparte un ciclo de 28 días', () => {
    const l = phaseLayout(28, 5, 14)
    expect(l.ovulationDay).toBe(14)
    expect(l.ranges).toEqual({ menstrual: [1, 5], folicular: [6, 12], ovulacion: [13, 15], lutea: [16, 28] })
    expect(l.fertile).toEqual([9, 15])
    expect(phaseOfDay(l, 1)).toBe('menstrual')
    expect(phaseOfDay(l, 8)).toBe('folicular')
    expect(phaseOfDay(l, 14)).toBe('ovulacion')
    expect(phaseOfDay(l, 22)).toBe('lutea')
    expect(phaseOfDay(l, 99)).toBe('lutea')
    expect(isFertileDay(l, 10)).toBe(true)
    expect(isFertileDay(l, 20)).toBe(false)
  })
  it('en un ciclo largo la ovulación se recorre, no la fase lútea', () => {
    const l = phaseLayout(34, 5, 14)
    expect(l.ovulationDay).toBe(20)
    expect(l.ranges.lutea).toEqual([22, 34])
  })
  it('todas las fases cubren el ciclo sin huecos, también en ciclos cortos', () => {
    for (const [L, P, Lu] of [[21, 7, 14], [15, 3, 14], [28, 5, 14], [45, 6, 12], [60, 14, 18]]) {
      const l = phaseLayout(L, P, Lu)
      let next = 1
      for (const p of PHASES) { expect(l.ranges[p.key][0]).toBe(next); expect(l.ranges[p.key][1]).toBeGreaterThanOrEqual(next); next = l.ranges[p.key][1] + 1 }
      expect(next).toBe(l.cycleLength + 1)
    }
  })
  it('las hormonas siguen el patrón conocido', () => {
    const l = phaseLayout(28, 5, 14)
    const at = (d: number) => hormonesAt(l, d)
    expect(at(13).lh).toBeGreaterThan(at(8).lh * 3)        // pico de LH antes de ovular
    expect(at(13).estrogen).toBeGreaterThan(at(3).estrogen) // estrógeno máximo antes de ovular
    expect(at(21).progesterone).toBeGreaterThan(0.8)        // progesterona alta a mitad de la fase lútea
    expect(at(5).progesterone).toBeLessThan(0.15)
    expect(at(28).progesterone).toBeLessThan(at(21).progesterone)
    for (let d = 1; d <= 28; d++) for (const v of Object.values(at(d))) { expect(v).toBeGreaterThanOrEqual(0); expect(v).toBeLessThanOrEqual(1) }
  })
  it('la ilustración cambia con el día', () => {
    const l = phaseLayout(28, 5, 14)
    expect(sceneAt(l, 2).shedding).toBe(true)
    expect(sceneAt(l, 12).follicle).toBeGreaterThan(sceneAt(l, 7).follicle)
    expect(sceneAt(l, 12).lining).toBeGreaterThan(sceneAt(l, 6).lining)
    expect(sceneAt(l, 15).eggTravel).toBeGreaterThan(0)
    expect(sceneAt(l, 16).corpus).toBeGreaterThan(sceneAt(l, 27).corpus)
    expect(sceneAt(l, 22).lining).toBe(1)
  })
})
