---
paths:
  - "app/src/test/**/*.kt"
  - "app/src/androidTest/**/*.kt"
---

# Reglas de los tests

- Tests unitarios en `app/src/test/` (JVM, rápidos) y de interfaz o de Hilt en `app/src/androidTest/` (necesitan emulador).
- Misma ruta de paquete que la clase probada y nombre `XxxTest`.
- Nombres de test en español y con comillas invertidas, describiendo el comportamiento:

  ```kotlin
  @Test
  fun `recoger con la caja vacia no cambia el dinero`() { ... }
  ```

- Estructura *Dado / Cuando / Entonces* (comentarios `// Dado`, `// Cuando`, `// Entonces`), igual que los criterios de aceptación.
- `ReglasJuego` se prueba con casos concretos y casos límite: nivel 1, tope alcanzado, tiempo negativo, saldo exacto.
- Los ViewModels se prueban con **repositorios falsos** escritos a mano (`FakeClubRepository` en `app/src/test/.../fakes/`), no con Firebase ni con mocks.
- Código con corrutinas: `runTest` y la regla `MainDispatcherRule`, que cambia `Dispatchers.Main` por un `TestDispatcher`. Para los `StateFlow`, Turbine (`test { awaitItem() }`) o leer `uiState.value` tras `advanceUntilIdle()`.
- Tests de interfaz con `createComposeRule()` sobre el composable sin estado (`XxxScreen`), buscando nodos por texto de `strings.xml` o por `contentDescription`.
- Un test que falla de forma intermitente se arregla o se borra; no se marca `@Ignore` sin un issue que lo explique.
- Antes de abrir una PR: `./gradlew testDebugUnitTest` en verde.
