# Arquitectura

La app sigue la [arquitectura recomendada por Google](https://developer.android.com/topic/architecture):
tres capas, flujo de datos en un solo sentido e inyección de dependencias.

## Carpetas

```
app/src/main/java/com/contadorsushis/
├── domain/            Las reglas. Kotlin puro, no conoce Android.
│   ├── model/         Counter, HistoryRecord, Cosmetic, Catalog…
│   ├── repository/    Interfaces: qué datos necesita la app
│   └── usecase/       Una clase por acción: sumar, reiniciar, comprar…
├── data/              De dónde salen los datos.
│   ├── local/         Base de datos Room: tablas (entity) y consultas (dao)
│   ├── mapper/        Traducen entity ⇄ model
│   └── repository/    Implementan las interfaces del dominio
├── ui/                Lo que se ve.
│   ├── theme/         Colores, tipografía y tema del Figma
│   ├── component/     Piezas que usan varias pantallas
│   ├── model/         Aspecto de cada fondo y sushi
│   ├── navigation/    Rutas y mapa de pantallas
│   └── counter/ history/ store/ inventory/ coins/    Una carpeta por pantalla
├── di/                Módulos de Hilt: conectan interfaces con implementaciones
├── MainActivity.kt    Única actividad
└── SushiCounterApplication.kt
```

La regla más importante es **hacia dónde apuntan las dependencias**:

```
ui ──▶ domain ◀── data
```

`domain` no importa nada de `ui` ni de `data`. Por eso las reglas se prueban en milisegundos, y
podrías cambiar Room por un servidor sin tocar ni las pantallas ni los casos de uso.

## Qué pasa al tocar el sushi

Es el mejor recorrido para empezar a leer el código:

1. `SushiPlate` detecta el toque y llama a `onClick`.
2. `CounterRoot` lo conecta con `CounterViewModel.onSushiClick()`.
3. El ViewModel lanza `IncrementCounterUseCase`.
4. El caso de uso, dentro de una transacción, suma 1 al contador y 1 a las monedas.
5. `RoomCounterRepository` y `RoomWalletRepository` lo escriben en la base de datos.
6. Room avisa del cambio por un `Flow`; el ViewModel arma un `CounterUiState` nuevo.
7. Compose redibuja lo que cambió.

Los eventos suben y el estado baja. Nadie le dice a la pantalla «pon un 4»: la pantalla
siempre refleja lo que hay en la base de datos.

## Archivos de cada pantalla

| Archivo | Responsabilidad |
|---|---|
| `XxxUiState` | Todo lo que la pantalla necesita para dibujarse |
| `XxxViewModel` | Produce el estado y recibe las acciones |
| `XxxRoot` | Une el ViewModel con la pantalla |
| `XxxScreen` | Solo dibuja: recibe estado y funciones, sin ViewModel |

Separar `Root` de `Screen` permite previsualizar y probar una pantalla con cualquier estado.

## Decisiones

- **Un módulo, no varios.** Las empresas grandes dividen la app en módulos de Gradle para compilar
  más rápido y repartir equipos. Con cinco pantallas solo estorbaría. Las carpetas ya marcan esas
  fronteras; si la app crece, `domain` y `data` pueden pasar a ser módulos casi sin cambios.
- **Casos de uso solo cuando hay una regla.** Reiniciar coordina historial y contador, así que tiene
  el suyo. Eliminar un registro es una llamada, y el ViewModel usa el repositorio directamente.
- **`TransactionRunner`.** Comprar toca dos tablas. Si la app se cerrara a la mitad, podrías perder
  las monedas sin recibir el artículo; la transacción guarda todo o nada.
- **El récord se calcula, no se guarda.** Es la cuenta más alta del historial. Guardarlo aparte
  permitiría que se contradijeran al eliminar registros.
- **Estado y eventos son distintos.** Un modal abierto es estado: permanece. El aviso «te faltan 3
  monedas» es un evento: ocurre una vez, y viaja por un `Channel`.
- **`PurchaseResult` en vez de excepciones.** Que falten monedas es normal, no un error.

## Reglas del juego

| Regla | Dónde está |
|---|---|
| +1 da una moneda | `IncrementCounterUseCase` |
| −1 quita una moneda; nada baja de 0 | `DecrementCounterUseCase` |
| Reiniciar guarda la cuenta y conserva las monedas | `ResetCounterUseCase` |
| Restaurar no da monedas ni borra el registro | `RestoreRecordUseCase` |
| RÉCORD aparece al superar (no igualar) la cuenta más alta | `ObserveIsNewRecordUseCase` |
| Precios y artículos gratuitos | `Cosmetic.kt` |

## Ejercicio: agregar un sushi

1. Agrega una entrada a `SushiSkin`, en `domain/model/Cosmetic.kt`.
2. Compila. Fallará en `CosmeticVisuals.kt`, porque falta decir cómo se ve.
3. Agrega su dibujo en `res/drawable` y su nombre en `strings.xml`, y complétalo ahí.

La tienda, el inventario y la base de datos no se tocan.

## Pruebas

| Archivo | Qué comprueba | Cómo |
|---|---|---|
| `domain/**` | Reglas | Con dobles en memoria (`fake/Fakes.kt`) |
| `data/RoomRepositoriesTest` | Consultas y transacciones | Room real, en memoria |
| `ui/AppFlowTest` | La app completa | Robolectric toca los botones como una persona |
| `ui/ScreenshotTest` | El aspecto | Compara con `src/test/screenshots` |
