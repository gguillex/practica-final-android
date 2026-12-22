---
name: nueva-pantalla
description: Crea el esqueleto de una pantalla de Compose siguiendo la arquitectura del proyecto (XxxScreen con Route y Screen sin estado, XxxViewModel con Hilt, XxxUiState, ruta @Serializable, entrada en el NavHost y textos en strings.xml). Usar cuando digan "crea la pantalla de...", "nueva pantalla" o al empezar una historia que añade una pantalla.
argument-hint: "[Nombre] [funcionalidad] [parámetro opcional]"
arguments: [nombre, funcionalidad, parametro]
---

# Nueva pantalla

Crea la pantalla **$nombre** (en adelante, `<Nombre>`) dentro de la funcionalidad `ui/$funcionalidad/`. Parámetro de navegación (opcional): `$parametro`.

Si falta el nombre o la funcionalidad, pregúntalos. El nombre va en español y en PascalCase (`Estadisticas`, `DetalleZona`).

## Antes de empezar

1. Lee `ui/navigation/Rutas.kt` y el `NavHost` para ver cómo están declaradas las demás rutas.
2. Si la pantalla ya existe como provisional (`PantallaProvisional`), sustitúyela en lugar de crear otra.
3. Comprueba si el ViewModel debe ser propio o compartido (por ejemplo, `ClubViewModel` en las pantallas del juego). Si dudas, pregunta.

## Archivos

Paquete base: `es.ucam.clubpadel`.

1. **`ui/$funcionalidad/<Nombre>UiState.kt`**: `data class <Nombre>UiState` inmutable con valores por defecto que representen "cargando" (`cargando: Boolean = true`, `@StringRes error: Int? = null`…).
2. **`ui/$funcionalidad/<Nombre>ViewModel.kt`** (si no es compartido): `@HiltViewModel class <Nombre>ViewModel @Inject constructor(...) : ViewModel()` con `MutableStateFlow` privado, `uiState: StateFlow` público y funciones de evento con nombre de acción. Si recibe parámetro de navegación, léelo con `savedStateHandle.toRoute<Ruta>()`.
3. **`ui/$funcionalidad/<Nombre>Screen.kt`**:
   - `<Nombre>Route(...)`: recibe las lambdas de navegación y el ViewModel por `hiltViewModel()` (de `androidx.hilt.lifecycle.viewmodel.compose`), recoge el estado con `collectAsStateWithLifecycle()` y llama a `<Nombre>Screen`.
   - `<Nombre>Screen(uiState, eventos…, modifier: Modifier = Modifier)`: sin estado propio, con Material 3.
   - `@Preview` de `<Nombre>Screen` con un estado de ejemplo.
4. **Ruta** en `ui/navigation/Rutas.kt`: `@Serializable data object <Nombre>` o, si hay parámetro, `@Serializable data class <Nombre>(val <parametro>: String)`.
5. **NavHost**: `composable<<Nombre>> { <Nombre>Route(...) }`, con las lambdas que navegan. Las pantallas nunca reciben el `NavController`.
6. **Textos** en `app/src/main/res/values/strings.xml`, con el prefijo de la pantalla (`estadisticas_titulo`).
7. **Test**: si el ViewModel tiene lógica, crea `app/src/test/.../<Nombre>ViewModelTest.kt` con un repositorio falso.

## Al terminar

- Explica en 4 o 5 líneas cómo llega un dato del repositorio a esta pantalla y cómo vuelve un evento, para que quien la pidió pueda contarlo en la defensa.
- Recuerda compilar con `./gradlew assembleDebug` y probarla en el emulador.
