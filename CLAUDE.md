# Club de Pádel Idle

Juego *idle* para Android: el jugador dirige un club de pádel cuyas 5 zonas ganan dinero aunque la app esté cerrada, y vuelve para recoger la caja y mejorarlas. Es la práctica final de Aplicaciones para Dispositivos Móviles (UCAM), hecha por cuatro personas con Scrum en sprints de una semana. La nota depende de que la app funcione y de que cada miembro **sepa explicar su código** en la defensa oral de enero.

- Enunciado: `Practica Final_presencial.pdf` · Plan original del juego: `Club de Pádel Idle plan de la práctica Android.pdf`
- Visión: `docs/vision.md` · Requisitos: `docs/requisitos.md` · Decisiones D1–D10: `docs/decisiones.md`
- Metodología, reparto y backlog: `docs/planificacion.md` · Tablero: `gh project item-list 2 --owner gguillex`
- Criterios de aceptación de cada historia: `gh issue view <n> -R gguillex/practica-final-android`

## Equipo

| Persona | GitHub | Guardián de (revisa las PRs de esa área) |
| --- | --- | --- |
| Guillermo (Product Owner) | `gguillex` | Arquitectura y Hilt |
| Abel | `Abelhc2003` | Datos, Firestore y reglas |
| Alejandro | `amarti48` | UI, tema y accesibilidad |
| Juanmi | `juanmi2109` | Calidad, tests y CI |

## Reglas de trabajo con Claude

- Trabaja por capas y explica el porqué: quien pide el código tiene que poder defenderlo sin mirarlo. Si algo no se ha visto en clase, dilo y justifícalo, o propón una alternativa más simple.
- No añadas librerías ni patrones avanzados sin preguntar. Las versiones se cambian solo en `gradle/libs.versions.toml`.
- Antes de programar, lee el issue y sus criterios de aceptación. Al terminar, comprueba cada criterio uno por uno.
- No toques código de una historia asignada a otra persona salvo que te lo pidan: el reparto está en el tablero.
- Nunca hagas commit ni push a `main`, ni `push --force`: todo entra por rama y PR. Un hook lo bloquea.
- Sin atribución a Claude en commits ni PRs (ni `Co-Authored-By` ni "Generated with"). Está desactivada en `.claude/settings.json` y un hook la bloquea.
- Si un enfoque falla dos veces, para y explica el problema en vez de probar a ciegas.

## Stack

- Kotlin 2.4 integrado en AGP 9: **no** se aplica el plugin `org.jetbrains.kotlin.android`. JDK 17, Gradle 9.9, *version catalog*.
- Jetpack Compose (BOM) con Material 3; iconos de `material-icons-core`.
- Navigation Compose 2.10 con rutas *type-safe* `@Serializable` (D9).
- MVVM con `ViewModel`, `StateFlow`, corrutinas y `Flow`.
- Hilt con KSP. `hiltViewModel()` se importa de `androidx.hilt.lifecycle.viewmodel.compose`.
- Firebase Auth y Cloud Firestore con el BoM de Firebase: módulos sin `-ktx`, que ya no existen. Sin Room (D3).
- WorkManager para la notificación de caja llena y `Canvas` para el gráfico (D4).
- `minSdk 26`, `compileSdk 37`, `targetSdk 37` (D10). Paquete `es.ucam.clubpadel` (D2).

## Arquitectura

UI → ViewModel → Repository → Firebase. Cada capa solo habla con la siguiente:

- **Pantallas (composables):** pintan el estado y envían eventos. Ni lógica de negocio ni Firebase.
- **ViewModels:** exponen un `StateFlow<XxxUiState>`, reciben los eventos y llaman a los repositorios. Nunca importan `android.content.Context` ni clases de Compose.
- **Repositorios:** los únicos que conocen Firebase. Interfaz + implementación (`ClubRepository` / `FirestoreClubRepository`) enlazadas con `@Binds`, para poder usar repositorios falsos en los tests. Devuelven `Flow` para observar y `Result` para las operaciones.
- **`ReglasJuego`:** funciones puras con todas las fórmulas (ingresos, coste, tope, pendiente, pistas, visitantes). Ningún número del juego vive en otro sitio.

```
app/src/main/java/es/ucam/clubpadel/
├── ClubPadelApplication.kt   @HiltAndroidApp
├── MainActivity.kt           @AndroidEntryPoint; solo llama a ClubPadelApp()
├── data/model/               Club, Zona, RegistroDia, ReglasJuego
├── data/repository/          AuthRepository, ClubRepository y sus implementaciones
├── di/                       Módulos de Hilt (Firebase, repositorios)
├── notifications/            CajaLlenaWorker y canal de notificación
└── ui/
    ├── ClubPadelApp.kt       Scaffold con la barra de navegación
    ├── navigation/           Rutas, NavHost y destinos de la barra
    ├── components/           Composables compartidos (carga, error…)
    ├── auth/  club/  estadisticas/  perfil/   Una carpeta por funcionalidad
    └── theme/                Tema de Material 3
```

## Modelo de datos (Firestore)

```
users/{uid}                          nombreClub, dinero: Long, ultimaRecogida: Timestamp, notificacionesActivas
users/{uid}/zonas/{zonaId}           nivel: Int    (zonaId: pistas, cafeteria, tienda, academia, recepcion)
users/{uid}/historial/{yyyy-MM-dd}   total: Long, porZona: Map<String, Long>
```

- Solo se guarda lo que cambia: los valores base de cada zona viven en `ReglasJuego`.
- `dinero` son monedas enteras (`Long`) y los cálculos redondean hacia abajo.
- Recoger y mejorar van siempre en una transacción. `ultimaRecogida` se escribe con `FieldValue.serverTimestamp()` (D6).
- Las reglas de seguridad están versionadas en `firestore.rules`: cada usuario solo lee y escribe `users/{suUid}/**`.

## Convenciones

- **Idioma (D8):** español en identificadores propios, comentarios, textos y commits. Sufijos técnicos en inglés: `ViewModel`, `Repository`, `Screen`, `UiState`.
- **Pantallas:** `InicioScreen.kt` contiene `InicioRoute` (obtiene el ViewModel y recoge el estado) e `InicioScreen` (sin estado: recibe `uiState` y lambdas, y tiene `@Preview`).
- **Estado:** un único `StateFlow` por ViewModel (`MutableStateFlow` privado + `asStateFlow()`), recogido con `collectAsStateWithLifecycle()`. El `UiState` es una `data class` inmutable con valores por defecto.
- **Eventos:** funciones públicas del ViewModel con nombre de acción: `recogerCaja()`, `mejorarZona(zonaId)`. Los efectos puntuales, como navegar tras el login, se guardan en el estado y la pantalla reacciona con `LaunchedEffect`.
- **Navegación:** las pantallas no reciben el `NavController`, solo lambdas (`onZonaClick: (String) -> Unit`). Las rutas viven en `ui/navigation/Rutas.kt`. Tras login, registro y cierre de sesión se limpia la pila con `popUpTo`.
- **Textos:** todo texto visible va en `res/values/strings.xml`. Todo icono o imagen lleva `contentDescription`, o `null` si es decorativo.
- **Compose:** el primer parámetro opcional de cada composable es `modifier: Modifier = Modifier`.
- **Errores:** los repositorios capturan las excepciones de Firebase y devuelven `Result.failure`; el ViewModel las traduce a un texto de `strings.xml`. La app nunca se cierra por un error de red.

Las reglas detalladas de cada capa están en `.claude/rules/` y se cargan solas al tocar esos archivos.

## Git

- **Ramas:** `feature/<ID>-<descripcion-corta>` desde `main` actualizada, por ejemplo `feature/HU-05-recoger-caja`. Una rama y una PR por issue.
- **Commits:** Conventional Commits con el ID y la descripción en español, en imperativo y minúscula: `feat(HU-05): recoger la caja con una transacción`. Tipos: `feat`, `fix`, `refactor`, `test`, `docs`, `chore`, `build`, `ci`. Commits pequeños, uno por paso lógico.
- **PRs:** con `.github/pull_request_template.md`. `Closes #n` si al fusionarla se cumple el criterio de aceptación; `Refs #n` si no. La aprueba alguien que no la ha programado, mejor el guardián del área.
- `main` aún no está protegida en GitHub (repo privado sin Pro). Se protegerá al hacer el repo público al final (D7).

## Comandos

```bash
./gradlew assembleDebug                 # compilar (en Windows: gradlew.bat)
./gradlew testDebugUnitTest             # tests unitarios
./gradlew testDebugUnitTest --tests "es.ucam.clubpadel.data.model.ReglasJuegoTest"   # una clase de tests
./gradlew lintDebug                     # lint (informe en app/build/reports/)
./gradlew connectedDebugAndroidTest     # tests instrumentados, con el emulador abierto
```

Para compilar hace falta `app/google-services.json`, que se descarga del proyecto de Firebase (TT-02).

## Definition of Done

1. Compila y pasa los tests y el lint (en GitHub Actions cuando exista TT-11).
2. Una PR la ha aprobado alguien que no la ha programado.
3. Se ha probado en el emulador, incluido el caso de error.
4. No tiene textos fijos: todo en `strings.xml`.
5. Está anotada en `docs/problemas.md` y en `docs/uso-ia.md` si se usó IA.

## Skills del proyecto

- `/implementar-historia HU-05`: implementa una historia capa a capa, con rama, tests y PR.
- `/nueva-pantalla Estadisticas`: esqueleto de una pantalla con su ruta, ViewModel y estado.
- `/abrir-pr`: commits, push y PR con las convenciones del equipo.
- `/revisar-pr 57`: revisión de una PR como guardián de arquitectura.
- `/cerrar-sprint 1`: resumen para la review y la retro a partir del tablero.
- `/preparar-defensa`: preguntas de examen sobre el código propio.
- `/registrar-ia`: entrada en `docs/uso-ia.md`.
