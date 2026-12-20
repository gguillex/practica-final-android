---
paths:
  - "app/src/test/**/*.kt"
  - "app/src/androidTest/**/*.kt"
---

# Reglas de los tests

- Tests unitarios en `app/src/test/` (JVM, rápidos) y de interfaz o de Hilt en `app/src/androidTest/` (necesitan emulador).
- Misma ruta de paquete que la clase probada y nombre `XxxTest`.
- Nombres de test en español, describiendo el comportamiento:
  - En `app/src/test/` (JVM), con comillas invertidas y espacios:

    ```kotlin
    @Test
    fun `recoger con la caja vacia no cambia el dinero`() { ... }
    ```

  - En `app/src/androidTest/`, **sin espacios** (`recoger_con_la_caja_vacia_no_cambia_el_dinero`): Android anterior a la API 30 no admite espacios en los nombres de método, y con `minSdk 26` el build de los tests instrumentados falla.
- Los tests instrumentados que usan Hilt llevan `@HiltAndroidTest` y `HiltAndroidRule` con `order = 0` (antes que la regla de Compose). El runner es `es.ucam.clubpadel.HiltTestRunner`.

- Estructura *Dado / Cuando / Entonces* (comentarios `// Dado`, `// Cuando`, `// Entonces`), igual que los criterios de aceptación.
- `ReglasJuego` se prueba con casos concretos y casos límite: nivel 1, tope alcanzado, tiempo negativo, saldo exacto.
- Los ViewModels se prueban con **repositorios falsos** escritos a mano (`FakeClubRepository` en `app/src/test/.../fakes/`), no con Firebase ni con mocks.
- Código con corrutinas: `runTest` y la regla `MainDispatcherRule`, que cambia `Dispatchers.Main` por un `TestDispatcher`. Para los `StateFlow`, Turbine (`test { awaitItem() }`) o leer `uiState.value` tras `advanceUntilIdle()`.
- Tests de interfaz con `createComposeRule()` sobre el composable sin estado (`XxxScreen`), buscando nodos por texto de `strings.xml` o por `contentDescription`.
- Un test que falla de forma intermitente se arregla o se borra; no se marca `@Ignore` sin un issue que lo explique.
- Antes de abrir una PR: `./gradlew testDebugUnitTest` en verde.
