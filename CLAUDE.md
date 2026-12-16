# Instrucciones del proyecto Savia

- Responder en español (México), tuteo.
- Hay dos apps: Android (`app/`) y la web/PWA para iPhone (`web/`, publicada en GitHub Pages desde la rama `Main`).
- Al terminar cualquier cambio: compilar y entregar el APK firmado (llave en `keystore/`, no se sube a git) y,
  si el cambio afecta a la web, **publicar directamente en `Main`** sin preguntar (autorizado por el dueño del repo).
  Antes de subir, pasar pruebas (`./gradlew :app:testDebugUnitTest`, `npm test` y los `web/scripts/e2e-*.mjs`).
- El flujo `.github/workflows/pages.yml` debe publicar desde `branches: [Main]`.
