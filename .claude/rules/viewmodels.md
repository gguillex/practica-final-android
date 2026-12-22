---
paths:
  - "app/src/main/java/**/*ViewModel.kt"
  - "app/src/main/java/**/*UiState.kt"
---

# Reglas de los ViewModels

- Anotados con `@HiltViewModel` y dependencias por constructor con `@Inject constructor(...)`. Solo reciben interfaces de repositorio (`ClubRepository`), nunca `FirebaseFirestore` ni `FirebaseAuth`.
- Prohibido importar `android.content.Context`, `android.app.*` o clases de Compose (`androidx.compose.*`). Si hace falta un texto, el estado guarda un `@StringRes Int` y la pantalla lo resuelve.
- Un único estado por ViewModel:

  ```kotlin
  private val _uiState = MutableStateFlow(InicioUiState())
  val uiState: StateFlow<InicioUiState> = _uiState.asStateFlow()
  ```

  Si el estado sale de un `Flow` del repositorio, usa `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), XxxUiState())`.
- Actualiza el estado con `_uiState.update { it.copy(...) }`, nunca asignando `value` a partir de una lectura anterior.
- `XxxUiState` es una `data class` inmutable, con valores por defecto que representan "cargando", y sin tipos mutables (`List`, no `MutableList`).
- Corrutinas siempre en `viewModelScope.launch`. Nada de `GlobalScope` ni `runBlocking`.
- Las operaciones devuelven `Result`: trata siempre los dos casos con `fold` / `onSuccess` / `onFailure` y deja un mensaje de error en el estado.
- Evita las acciones duplicadas (doble pulsación en Recoger o Mejorar): marca `enCurso = true` en el estado mientras dura la operación y desactiva el botón.
- `ClubViewModel` lo comparten Inicio, Club, Detalle y Estadísticas: se obtiene con el `NavBackStackEntry` del grafo de juego, no uno por pantalla.
- Cálculos del juego solo con `ReglasJuego`. El ViewModel no contiene fórmulas.
