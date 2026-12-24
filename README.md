# Contador de sushis

App Android en Kotlin y Jetpack Compose para contar los sushis que te comes. Cada sushi da una
moneda; con las monedas se desbloquean fondos y sushis nuevos.

## Abrir el proyecto en IntelliJ IDEA

1. Instala el plugin **Android** (Settings → Plugins → Marketplace) y reinicia.
2. Abre esta carpeta y acepta **Load Gradle Project**.
3. En Settings → Build Tools → Gradle, usa el JDK 21 (sirve del 17 en adelante).
4. Elige un teléfono o emulador con Android 8.0 o posterior y ejecuta `app`.

## Comandos

| Comando | Qué hace |
|---|---|
| `./gradlew assembleDebug` | Genera `app/build/outputs/apk/debug/app-debug.apk` |
| `./gradlew installDebug` | La instala en el teléfono conectado |
| `./gradlew testDebugUnitTest` | Corre las pruebas (no necesita teléfono) |
| `./gradlew recordRoborazziDebug` | Vuelve a guardar las capturas de referencia |
| `./gradlew verifyRoborazziDebug` | Falla si alguna pantalla cambió de aspecto |
| `./gradlew lintDebug` | Análisis estático de Android |

## Para estudiar

Empieza por [docs/ARQUITECTURA.md](docs/ARQUITECTURA.md).

Las fuentes Bagel Fat One y Zen Maru Gothic se usan bajo la licencia SIL OFL
([docs/licencias](docs/licencias)). Se recortaron a los caracteres latinos para reducir su peso.
