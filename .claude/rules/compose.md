---
paths:
  - "app/src/main/java/**/ui/**/*.kt"
  - "app/src/main/res/**/*.xml"
---

# Reglas de la capa de interfaz (Jetpack Compose)

## Estructura de una pantalla

- Un archivo `XxxScreen.kt` por pantalla con dos composables:
  - `XxxRoute(onNavegar…: () -> Unit, viewModel: XxxViewModel = hiltViewModel())`: recoge el estado con `collectAsStateWithLifecycle()` y conecta los eventos. Es lo único que llama el `NavHost`.
  - `XxxScreen(uiState: XxxUiState, onAccion…: () -> Unit, modifier: Modifier = Modifier)`: sin estado propio ni ViewModel, para poder previsualizarla y probarla.
- Al menos un `@Preview` de `XxxScreen` con datos de ejemplo, en modo claro y oscuro si cambia el aspecto.
- Composables reutilizables de varias pantallas en `ui/components/`; los de una sola funcionalidad, en su carpeta.

## Estado y eventos

- El estado de negocio vive en el ViewModel. En el composable, solo estado de interfaz efímero con `remember` / `rememberSaveable` (texto de un campo mientras se escribe, si un menú está abierto).
- Nunca llames a un repositorio ni a Firebase desde un composable.
- Efectos puntuales (navegar tras el login, mostrar un `Snackbar`): la pantalla reacciona a un campo del `UiState` con `LaunchedEffect(clave)` y avisa al ViewModel cuando lo ha consumido.
- Lambdas con nombre de evento: `onRecogerClick`, `onZonaClick(zonaId)`.

## Material 3 y aspecto

- Solo componentes de `androidx.compose.material3`: `Scaffold`, `TopAppBar`, `NavigationBar`, `Card`, `Button`, `Switch`, `ModalBottomSheet`…
- Colores y tipografía siempre desde `MaterialTheme.colorScheme` y `MaterialTheme.typography`, nunca `Color(0xFF…)` en una pantalla. Los colores del juego viven en `ui/theme/`.
- Medidas en múltiplos de 4 dp. Zonas táctiles de al menos 48 dp.
- Respeta los *insets* (la app se dibuja de borde a borde): usa el `innerPadding` del `Scaffold`.

## Textos y accesibilidad

- Ningún texto visible escrito en el código: `stringResource(R.string.…)`. Plurales con `pluralStringResource`. Números con formato desde el ViewModel o con `%1$d` en el recurso.
- Todo `Icon` e `Image` lleva `contentDescription` con un recurso de texto, o `null` si es decorativo.
- Las zonas del club tienen descripción accesible ("Pistas, nivel 3") en la escena y en la lista.

## Listas y rendimiento

- `LazyRow` / `LazyColumn` con `key = { it.id }` en `items`.
- El contador de la caja se recompone como mucho una vez por segundo: el tic lo emite el ViewModel, no un bucle en el composable.
