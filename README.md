# Club de Pádel Idle

Juego *idle* para Android: diriges un club de pádel con cinco zonas. Cuatro (pistas, cafetería, tienda y academia) ganan monedas aunque la app esté cerrada, y la quinta, la recepción, amplía la caja donde se guardan. Vuelves para recoger la caja, mejoras las zonas y el club crece.

Práctica final de Aplicaciones para Dispositivos Móviles (UCAM), hecha en equipo con Scrum.

| Inicio | Club | Estadísticas | Ranking | Perfil |
| --- | --- | --- | --- | --- |
| ![Inicio](docs/capturas/inicio.png) | ![Club con el panel de mejora](docs/capturas/club.png) | ![Estadísticas](docs/capturas/estadisticas.png) | ![Ranking](docs/capturas/ranking.png) | ![Perfil](docs/capturas/perfil.png) |

En tablet (ancho Expanded) la navegación pasa a un rail lateral y Inicio enseña la lista y el detalle a la vez:

![Inicio en tablet](docs/capturas/inicio-tablet.png)

Las capturas salen del emulador en español de España con [`CapturasPantallaTest`](app/src/androidTest/java/es/ucam/clubpadel/capturas/CapturasPantallaTest.kt), que monta la app con datos de ejemplo y repositorios falsos (sin Firebase).

## Qué hace

- **Cuenta:** registro con nombre del club, inicio de sesión recordado y cierre de sesión (Firebase Auth).
- **Caja:** se llena sola con los ingresos de las zonas hasta un tope de 2 h por nivel de recepción. Recoger suma la caja al dinero en una transacción de Firestore con la hora del servidor.
- **Zonas:** cada nivel sube los ingresos; el coste crece un 15 % por nivel. Se mejoran desde el Detalle o desde el panel de la escena.
- **Escena 2D del club** con las cinco zonas en su sitio; las pistas construidas son `min(nivel, 6)` y su aspecto cambia en los niveles 5 y 10.
- **Estadísticas** de los últimos 7 días: gráfico de barras dibujado con `Canvas`, reparto por zona y lista diaria.
- **Ranking global** de los 20 clubes que más han ganado, con el propio destacado. Cuenta todo lo recogido, no el saldo: gastar en mejoras no hace bajar puestos.
- **Escudo del club:** una foto hecha con la cámara desde el Perfil, que también sale en la cabecera de Inicio. El permiso se pide al pulsar el botón y sin cámara se juega igual.
- **Aviso de caja llena** con WorkManager, activable desde el Perfil (pide `POST_NOTIFICATIONS` en Android 13+).
- **Sin conexión:** se ve el club guardado en caché y un aviso explica que recoger y mejorar necesitan internet.
- **Adaptativo:** barra inferior en móvil, rail en tablet y lista con detalle en pantallas anchas.

## Cómo ejecutarlo

Requisitos: Android Studio reciente, JDK 17 y un emulador o móvil con Android 8.0 (API 26) o superior.

1. Clona el repositorio y ábrelo en Android Studio.
2. `app/google-services.json` ya viene incluido en el repositorio: conecta la app con el proyecto de Firebase del equipo (`club-padel-idle`), así que compila y funciona sin descargar nada. En el proyecto de Firebase tienen que estar activados **Authentication** (email y contraseña) y **Cloud Firestore**, con las reglas de [`firestore.rules`](firestore.rules).
3. Ejecuta la configuración `app`, o desde la terminal:

```bash
./gradlew installDebug          # en Windows: .\gradlew.bat installDebug
```

### Comandos útiles

```bash
./gradlew assembleDebug                 # compilar
./gradlew testDebugUnitTest             # tests unitarios (JVM, sin emulador)
./gradlew lintDebug                     # lint (informe en app/build/reports/)
./gradlew connectedDebugAndroidTest     # tests instrumentados, con el emulador abierto
```

### Modo demo (x60)

Para enseñar el aviso de caja llena sin esperar dos horas, pon `MODO_DEMO = true` en [`ReglasJuego.kt`](app/src/main/java/es/ucam/clubpadel/data/model/ReglasJuego.kt) y vuelve a instalar: un segundo real cuenta como un minuto y la caja se llena en 2 minutos. No se sube a `main` activado (un test lo comprueba).

### Imágenes de la escena

Son 16 WebP en `app/src/main/res/drawable-nodpi/`: `fondo_club` y tres aspectos de cada zona (`pistas_1` a `pistas_3`, `cafeteria_1` a `cafeteria_3`, etc.), que cambian en los niveles 5 y 10. Se cargan por nombre desde [`ImagenesClub.kt`](app/src/main/java/es/ucam/clubpadel/ui/club/escena/ImagenesClub.kt), y el alto de cada hueco de la escena sale de la proporción de su imagen. Para cambiar una imagen basta con sustituir su WebP manteniendo el nombre y la proporción.

## Arquitectura

MVVM por capas. Cada capa solo habla con la siguiente:

```
Pantallas (Compose) → ViewModels (StateFlow) → Repositorios (interfaces) → Firebase / Android
                                    ↘ ReglasJuego (funciones puras con todos los números)
```

- **Pantallas:** cada una tiene una `XxxRoute` (obtiene el ViewModel y recoge el estado con `collectAsStateWithLifecycle`) y una `XxxScreen` sin estado que recibe `uiState` y lambdas, con `@Preview`. No reciben el `NavController`.
- **ViewModels:** exponen un único `StateFlow<XxxUiState>` inmutable. `ClubViewModel` se comparte entre Inicio, Club, Detalle y Perfil (vive en la entrada del grafo del juego) y combina el club de Firestore, un tic por segundo para la caja y las operaciones en marcha. No importan `Context` ni Compose.
- **Repositorios:** interfaz + implementación enlazadas con `@Binds` de Hilt (`ClubRepository` / `FirestoreClubRepository`, `AuthRepository`, `ConexionRepository`, `ProgramadorAvisos`). Devuelven `Flow` para observar y `Result` para las operaciones; los errores de Firebase se traducen a `ErrorClub` / `ErrorAuth`. En los tests se cambian por falsos.
- **`ReglasJuego`:** ingresos, coste, tope, pendiente, aspecto, pistas, visitantes y el factor de la demo. Ningún número del juego vive en otro sitio.

```
app/src/main/java/es/ucam/clubpadel/
├── data/model/          Club, Zona, RegistroDia, PuestoRanking, ReglasJuego
├── data/repository/     Auth, Club (Firestore), Conexión, Reloj
├── di/                  Módulos de Hilt
├── notifications/       Canal, CajaLlenaWorker y ProgramadorAvisos (WorkManager)
└── ui/
    ├── ClubPadelApp.kt  Barra inferior o rail según el ancho, aviso sin conexión y NavHost
    ├── navigation/      Rutas type-safe, NavHost, AnchoVentana
    ├── auth/  club/  estadisticas/  ranking/  perfil/   Una carpeta por funcionalidad
    ├── club/escena/     Escena 2D: huecos, imágenes por nombre y solares
    ├── components/      Tarjetas, botones, estados de carga y error, animación de recogida
    └── theme/           Material 3 con la paleta y la tipografía Barlow de los bocetos
```

### Datos en Firestore

```
users/{uid}                          nombreClub, dinero, ultimaRecogida (hora del servidor), notificacionesActivas, escudo (opcional)
users/{uid}/zonas/{zonaId}           nivel
users/{uid}/historial/{yyyy-MM-dd}   total, porZona
ranking/{uid}                        nombreClub, totalGanado
```

Recoger y mejorar son transacciones que también suman lo cobrado al historial del día y al ranking con `FieldValue.increment`. Cada usuario solo puede leer y escribir lo suyo; el ranking lo lee cualquiera con sesión (`firestore.rules`).

**Las reglas se publican a mano** en la consola de Firebase. Si las publicadas no incluyen `ranking`, recoger y mejorar fallan, porque la transacción también escribe ahí.

Más detalle en [`docs/arquitectura.md`](docs/arquitectura.md), [`docs/datos.md`](docs/datos.md) y [`docs/diseno.md`](docs/diseno.md). La hoja [`docs/equilibrado.xlsx`](docs/equilibrado.xlsx) simula la primera semana de juego con las mismas fórmulas.

## Stack

Kotlin 2.4 (integrado en AGP 9) · Jetpack Compose con Material 3 · Navigation Compose con rutas `@Serializable` · Hilt con KSP · Firebase Auth y Cloud Firestore · WorkManager · Corrutinas y `Flow` · JUnit, Turbine, Compose UI Test. `minSdk 26`, `targetSdk 37`. Las versiones están en [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

## Tests

- **Unitarios (JVM):** `ReglasJuegoTest`, `RegistroDiaTest`, `ClubViewModelTest`, `AuthViewModelTest`, `EstadisticasViewModelTest`, `RankingViewModelTest`, `ConexionViewModelTest`, `ThemeTest` (contraste WCAG) y otros. Usan repositorios falsos y un reloj falso que avanza con el reloj virtual de las corrutinas.
- **Instrumentados (emulador):** pantallas sin estado (Inicio, Club, Perfil, Ranking, Login), el flujo de la cámara con respuestas simuladas, navegación completa y recoger la caja con Hilt y repositorios falsos (`@TestInstallIn`), el aviso real de WorkManager y el modo avión real. Pasan en móvil y en tablet.

GitHub Actions ([`android.yml`](.github/workflows/android.yml)) compila y pasa los unitarios y el lint en cada PR y en cada push a `main`. Los instrumentados se ejecutan en local.

## Licencias

Las fuentes Barlow y Barlow Condensed se distribuyen con la SIL Open Font License ([`docs/licencias/OFL-Barlow.txt`](docs/licencias/OFL-Barlow.txt)).
