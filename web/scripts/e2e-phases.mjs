// Guía de fases del ciclo y fondos decorativos.
import { withApp } from './pw.mjs'
const fails = []
const check = (ok, m) => { if (!ok) { fails.push(m); console.error('FALLA:', m) } else console.log('ok  ', m) }
const errors = await withApp({ seed: 'person' }, async ({ page, go, shot, auditInputs }) => {
  await page.waitForSelector('.tabbar')
  await go('/ciclo')
  await page.locator('button.cy-phase').click()
  await page.getByTestId('ph-name').waitFor()
  check((await page.getByTestId('ph-day').innerText()).includes('Día 12'), 'abre en el día de hoy del ciclo (12)')
  await shot('phases_today', true)
  for (const [tab, name] of [['Menstruación', 'Menstruación'], ['Folicular', 'Fase folicular'], ['Ovulación', 'Ovulación'], ['Lútea', 'Fase lútea']]) {
    await page.getByRole('tab', { name: tab }).click()
    check((await page.getByTestId('ph-name').innerText()) === name, `pestaña ${tab} → ${name}`)
  }
  await shot('phases_lutea', true)
  await page.locator('input[type=range]').fill('2')
  check((await page.getByTestId('ph-name').innerText()) === 'Menstruación' && await page.getByText('El endometrio se desprende').count() === 1, 'el deslizador cambia el día y la ilustración')
  const box = await page.locator('.ph-chart').boundingBox()
  await page.mouse.click(box.x + box.width * 0.5, box.y + box.height * 0.5)
  check((await page.getByTestId('ph-name').innerText()) === 'Ovulación', 'tocar la gráfica a la mitad lleva a la ovulación')
  await page.getByRole('button', { name: /Ir a hoy/ }).click()
  check((await page.getByTestId('ph-day').innerText()).includes('Día 12'), '"Ir a hoy" regresa al día actual')
  await page.getByRole('button', { name: '¿Qué es la ventana fértil?' }).click()
  check(await page.getByText('lo que viven los espermatozoides').count() === 1, 'las preguntas frecuentes se despliegan')
  check((await auditInputs()).length === 0, 'campos de 16px o más')
  // Fondos
  await go('/ajustes')
  await page.getByRole('button', { name: 'Corazones' }).click()
  await page.waitForFunction(() => document.documentElement.dataset.wallpaper === 'hearts', null, { timeout: 5000 }).catch(() => {})
  check(await page.evaluate(() => document.documentElement.dataset.wallpaper) === 'hearts', 'se aplica el fondo de corazones')
  check(await page.evaluate(() => getComputedStyle(document.querySelector('.page-body')).backgroundImage.startsWith('url(')), 'el fondo se pinta detrás del contenido')
  await page.reload(); await page.waitForSelector('.page')
  check(await page.evaluate(() => document.documentElement.dataset.wallpaper) === 'hearts', 'el fondo se conserva al recargar')
  await go('/'); await shot('wall_hearts')
  await go('/ajustes'); await page.getByRole('button', { name: 'Flores' }).click(); await page.waitForTimeout(400); await shot('wall_settings'); await go('/sintomas'); await shot('wall_flowers')
  for (const [name, key] of [['Gatitos', 'cats'], ['Perritos', 'dogs'], ['Solecitos', 'suns'], ['Estrellas', 'stars']]) {
    await go('/ajustes'); await page.getByRole('button', { name }).click()
    await page.waitForFunction((k) => document.documentElement.dataset.wallpaper === k, key, { timeout: 5000 }).catch(() => {})
    check(await page.evaluate(() => getComputedStyle(document.querySelector('.page-body')).backgroundImage.startsWith('url(')), `fondo ${name} aplicado`)
    await go('/'); await shot('wall_' + key)
  }
  await go('/ajustes'); await shot('wall_picker')
})
if (errors.length) check(false, 'errores de consola: ' + errors.slice(0, 3).join(' | '))
await withApp({ seed: 'empty', dark: true }, async ({ page, go, shot }) => {
  await page.waitForSelector('.tabbar'); await go('/ciclo/fases'); await page.getByTestId('ph-name').waitFor()
  check((await page.getByTestId('ph-day').innerText()).includes('Día 1'), 'sin datos muestra un ciclo típico desde el día 1')
  await shot('phases_empty_dark', true)
})
console.log(fails.length ? `CON FALLAS (${fails.length})` : 'OK'); process.exitCode = fails.length ? 1 : 0
