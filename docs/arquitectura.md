# Arquitectura

AN-06 · Cómo está organizado el código del Club de Pádel Idle: capas, paquetes, ViewModels y repositorios.

## Capas

MVVM con el patrón Repository. Cada capa solo conoce a la siguiente:

```mermaid
flowchart LR
    P["Pantallas<br/>(Compose)"] -- eventos --> VM["ViewModels"]
    VM -- StateFlow --> P
    VM -- "suspend → Result" --> R["Repositorios<br/>(interfaces)"]
    R -- Flow --> VM
    R --> F["Firebase / Android"]
    VM --> J["ReglasJuego<br/>(funciones puras)"]
    R --> J
```

| Capa | Qué hace | Qué no hace |
| --- | --- | --- |
| **Pantallas** | `XxxRoute` obtiene el ViewModel y recoge el estado con `collectAsStateWithLifecycle()`; `XxxScreen` lo pinta y avisa con lambdas. Los permisos de Android se piden aquí, porque necesitan la `Activity`. | Cálculos del juego, acceso a Firebase, usar el `NavController` |
| **ViewModels** | Exponen un único `StateFlow` inmutable, reciben los eventos y traducen los errores a textos de `strings.xml` (`@StringRes Int`). | Importar `Context`, clases de Compose o Firebase |
| **Repositorios** | Leen y escriben en Firebase. Devuelven `Flow` para observar y `Result` para las operaciones; las excepciones salen como `ErrorAuth` o `ErrorClub`. | Conocer las pantallas |
| **`ReglasJuego`** | Todas las fórmulas y números del juego, en funciones puras. | Leer la hora o Firestore |

## Paquetes

```
app/src/main/java/es/ucam/clubpadel/
├── ClubPadelApplication.kt  @HiltAndroidApp y canal de notificaciones
├── MainActivity.kt          @AndroidEntryPoint; solo monta ClubPadelApp()
├── data/model/              Club, Zona, RegistroDia, PuestoRanking y ReglasJuego
├── data/repository/         Repositorios, EsquemaFirestore (nombres de campos) y Reloj
├── di/                      Módulos de Hilt
├── notifications/           Canal, CajaLlenaWorker y ProgramadorAvisos (WorkManager)
└── ui/
    ├── ClubPadelApp.kt      Barra o rail según el ancho, aviso sin conexión y NavHost
    ├── navigation/          Rutas, NavHost, destinos de la barra y AnchoVentana
    ├── auth/                Login y Registro
    ├── club/                Inicio, Club y Detalle; escena/ y efectos/
    ├── estadisticas/  ranking/  perfil/
    ├── components/          Composables compartidos
    └── theme/               Material 3: colores y tipografía
```

## ViewModels

| ViewModel | Pantallas | De dónde sale su estado |
| --- | --- | --- |
| `AuthViewModel` | Login, Registro y Perfil (email y cerrar sesión) | `MutableStateFlow` que cambian sus propias funciones |
| `ClubViewModel` | Inicio, Club, Detalle y Perfil | `combine` de los datos de Firestore, un tic por segundo (la caja sube sola) y las operaciones en marcha |
| `EstadisticasViewModel` | Estadísticas | Historial de los últimos 7 días |
| `RankingViewModel` | Ranking | Los 20 primeros clubes, en tiempo real |
| `ConexionViewModel` | `ClubPadelApp` (aviso sin conexión) | Si hay red |

`ClubViewModel` se **comparte**: `viewModelDelGrafoJuego()` lo pide a la entrada de `GrafoJuego` en la pila de navegación, no a cada pantalla. Hay una sola instancia, el club se escucha una sola vez y todo se destruye al cerrar sesión. El resto se piden con `hiltViewModel()` normal.

Los estados que salen de un `Flow` usan `stateIn(WhileSubscribed(5_000))`: con la app en segundo plano se quitan las escuchas, y los 5 segundos de margen evitan reiniciarlas al girar la pantalla.

## Repositorios e inyección

| Interfaz | Implementación | Para qué |
| --- | --- | --- |
| `AuthRepository` | `FirebaseAuthRepository` | Registro, sesión y cierre de sesión |
| `ClubRepository` | `FirestoreClubRepository` | Club, zonas, historial, recoger, mejorar, escudo y ranking |
| `ConexionRepository` | `AndroidConexionRepository` | Si hay red |
| `Reloj` | `RelojDelSistema` | La hora actual |
| `ProgramadorAvisos` | `WorkManagerProgramadorAvisos` | Programar y cancelar el aviso de caja llena |

- `FirebaseModule` crea `FirebaseAuth` y `FirebaseFirestore` con `@Provides`: es el único sitio con `getInstance()`.
- `RepositoryModule` y `NotificacionesModule` unen cada interfaz con su implementación con `@Binds`.
- En los tests, los falsos ocupan el lugar de las implementaciones: por constructor en los unitarios y con `@TestInstallIn` en los instrumentados. Solo `FirebaseModuleTest` toca Firebase, para comprobar que Hilt lo inyecta.

## Un ejemplo completo: recoger la caja

1. `CajaCard` llama a `onRecogerClick`, que `InicioRoute` une con `ClubViewModel.recogerCaja()`.
2. El ViewModel comprueba que no hay otra recogida en marcha y que hay red, y pone `recogiendo = true`.
3. `FirestoreClubRepository.recogerCaja()` lee, calcula con `ReglasJuego` y escribe, todo en una transacción.
4. Firestore avisa a la escucha de `observarClub()`; el `StateFlow` emite el dinero nuevo y Compose repinta.
5. Si algo falla, llega un `Result.failure(ErrorClub)` y la pantalla enseña un `Snackbar`.
