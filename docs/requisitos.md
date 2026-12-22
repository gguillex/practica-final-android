# Requisitos

AN-02 · Requisitos funcionales y no funcionales del Club de Pádel Idle, con su prioridad MoSCoW y la historia del backlog que los implementa.

- **Prioridad:** *Must* = MVP, imprescindible para aprobar; *Should* = segundo nivel; *Could* = si sobra tiempo; *Won't* = vía futura.
- **Criterios de aceptación:** cada historia los tiene en su issue de GitHub, en formato *Dado / Cuando / Entonces*. Aquí solo se resume qué debe cumplirse.
- **Identificadores:** `RF-xx` (funcional) y `RNF-xx` (no funcional). No se reutilizan: si un requisito se descarta, se marca como tal.

## Requisitos funcionales

### Cuenta y sesión

| ID | Requisito | Prioridad | Historia |
| --- | --- | --- | --- |
| RF-01 | El jugador puede registrarse con email, contraseña y nombre del club. | Must | HU-01 |
| RF-02 | Al registrarse se crea su club con 100 monedas y las 5 zonas en nivel 1, y entra directamente en Inicio. | Must | HU-01 |
| RF-03 | Si el email ya existe, la contraseña es demasiado corta o falta algún campo, se muestra un mensaje de error claro y no se crea nada. | Must | HU-01 |
| RF-04 | El jugador puede iniciar sesión con email y contraseña; si se equivoca, ve un mensaje de error. | Must | HU-02 |
| RF-05 | La app recuerda la sesión: al reabrirla, el jugador entra directamente en Inicio. | Must | HU-02 |
| RF-06 | El jugador puede cerrar sesión desde Perfil; vuelve a Login y el botón Atrás no le devuelve a pantallas de la sesión anterior. | Must | HU-03, HU-10 |

### Juego

| ID | Requisito | Prioridad | Historia |
| --- | --- | --- | --- |
| RF-07 | Inicio muestra el dinero, la caja pendiente, los jugadores en pista y las 5 zonas en una lista horizontal (`LazyRow`). | Must | HU-07 |
| RF-08 | La caja calcula lo ganado con la app cerrada desde la última recogida, sin pasar del tope, y en pantalla sube cada segundo. | Must | HU-04 |
| RF-09 | El jugador puede recoger la caja: el dinero sube lo pendiente y la caja vuelve a 0. Dos pulsaciones rápidas no cobran dos veces. | Must | HU-05 |
| RF-10 | La hora de la recogida la fija el servidor, no el reloj del móvil. | Must | HU-05 (D6) |
| RF-11 | Al tocar una zona se abre su detalle, que recibe el identificador de la zona y muestra nivel, ingresos, coste de la mejora y botón Mejorar. | Must | HU-08 |
| RF-12 | El jugador puede mejorar una zona si tiene saldo suficiente: sube un nivel y se descuenta el coste. Sin saldo, el botón está desactivado. El saldo nunca es negativo. | Must | HU-06 |
| RF-13 | Mejorar recepción sube el tope de la caja (2 horas por nivel). | Must | HU-06, TT-08 |
| RF-14 | Perfil muestra el nombre del club y el botón de cerrar sesión. | Must | HU-10 |

### Estadísticas y avisos

| ID | Requisito | Prioridad | Historia |
| --- | --- | --- | --- |
| RF-15 | Cada recogida se suma al historial del día, en total y por zona. | Should | HU-11 |
| RF-16 | Estadísticas muestra un gráfico de barras de los últimos 7 días (con `Canvas`), el reparto por zona y una lista diaria; los días sin recogidas salen a 0. | Should | HU-12 |
| RF-17 | Al recoger se programa un único aviso para cuando la caja esté llena. | Should | HU-13 |
| RF-18 | El aviso se activa desde un interruptor del Perfil, que pide el permiso de notificaciones en Android 13 o superior. Si se deniega, el interruptor queda desactivado y un texto explica cómo activarlo. | Should | HU-14 |

### Escena del club

| ID | Requisito | Prioridad | Historia |
| --- | --- | --- | --- |
| RF-19 | Pantalla Club con una escena 2D vista desde arriba: cada zona en su hueco, con un aspecto según su nivel y tantas pistas como `min(nivel, 6)`. | Should | HU-15, TT-13 |
| RF-20 | Inicio muestra una vista previa no interactiva de la escena que abre la pantalla Club. | Should | HU-15 |
| RF-21 | Al tocar un edificio de la escena se abre un panel de mejora que usa la misma operación que el Detalle. | Should | HU-16 |

### Extras

| ID | Requisito | Prioridad | Historia |
| --- | --- | --- | --- |
| RF-22 | Factor de velocidad x60 para la demo, desactivado en la versión normal. | Should | HU-21 |
| RF-23 | Animación de una moneda que sube al recoger, sin bloquear la interfaz. | Could | HU-20 |
| RF-24 | Escudo del club con una foto de la cámara (reserva de funcionalidad avanzada). | Could | HU-22 |
| RF-25 | Ranking global por dinero total. | Could | HU-23 |
| RF-26 | Torneo de fin de semana con ingresos x2. | Won't | HU-24 |

## Requisitos no funcionales

| ID | Categoría | Requisito | Prioridad | Cómo se comprueba |
| --- | --- | --- | --- | --- |
| RNF-01 | Plataforma | Android 8.0 o superior (`minSdk 26`), compilado contra la API 37. | Must | `app/build.gradle.kts` (D10) |
| RNF-02 | Tecnología | Interfaz 100 % en Jetpack Compose con Material 3, sin layouts XML. | Must | Revisión de código |
| RNF-03 | Arquitectura | MVVM en capas UI → ViewModel → Repository → Firebase: las pantallas no acceden a Firebase y solo los repositorios lo conocen. | Must | Revisión de PRs (guardián de arquitectura) |
| RNF-04 | Arquitectura | Las dependencias se inyectan con Hilt; ninguna clase crea sus repositorios ni instancias de Firebase. | Must | Revisión de código |
| RNF-05 | Estado | Cada ViewModel expone un único `StateFlow` de estado de pantalla, que la interfaz consume con `collectAsStateWithLifecycle`. El estado sobrevive a la rotación. | Must | Prueba de rotación en el emulador |
| RNF-06 | Integridad | Recoger y mejorar se hacen en una transacción de Firestore: nunca se cobra dos veces ni se gasta dinero que no se tiene. | Must | Prueba de doble pulsación y tests |
| RNF-07 | Seguridad | Las reglas de Firestore solo dejan a cada usuario leer y escribir sus propios datos. | Must | TT-09: un usuario no puede leer `users/{otroUid}` |
| RNF-08 | Seguridad | No se suben al repositorio contraseñas, claves privadas ni keystores. | Must | `.gitignore` y revisión de PRs (D7) |
| RNF-09 | Fiabilidad | Sin conexión la app no se cierra: muestra los últimos datos de la caché y un aviso claro. | Must | HU-19, modo avión |
| RNF-10 | Usabilidad | Cada pantalla muestra un indicador mientras carga y un mensaje comprensible si algo falla. | Must | HU-09 |
| RNF-11 | Adaptabilidad | Barra inferior en ventanas compactas y rail lateral en medianas y expandidas; en tablet, lista y detalle a la vez. | Should | HU-17, HU-18: móvil, tablet y rotación |
| RNF-12 | Accesibilidad | Todos los textos en `strings.xml`; imágenes e iconos con `contentDescription`; zonas táctiles de al menos 48 dp. | Must | Revisión de PRs y Accessibility Scanner |
| RNF-13 | Accesibilidad | Modo claro y oscuro con los colores del tema. | Must | TT-10 |
| RNF-14 | Rendimiento | La interfaz no se bloquea: el acceso a datos va en corrutinas y el contador no recompone más de una vez por segundo. | Should | Prueba en el emulador |
| RNF-15 | Mantenibilidad | Las fórmulas del juego viven en funciones puras de `ReglasJuego`, cubiertas por tests unitarios. | Must | TT-08: `./gradlew test` |
| RNF-16 | Calidad | Cada PR compila y pasa los tests y el lint en GitHub Actions, y la aprueba alguien que no la ha programado. | Should | TT-11 |
| RNF-17 | Idioma | Interfaz, código propio, documentación y commits en español (D8). | Must | Revisión de PRs |

## Trazabilidad con el enunciado

### Requisitos visuales

| Enunciado | Pantalla | Requisitos |
| --- | --- | --- |
| Pantalla de login | Login | RF-04, RF-05 |
| Pantalla de registro si no estás logueado | Registro | RF-01 – RF-03 |
| Pantalla de Inicio con elementos de la temática | Inicio | RF-07, RF-08, RF-09, RF-20 |
| Pantalla de detalle | Detalle de zona | RF-11, RF-12 |
| Pantalla de perfil/ajustes | Perfil | RF-06, RF-14, RF-18 |
| Pantalla de funcionalidades avanzadas | Estadísticas (y Club) | RF-16, RF-19 |

### Requisitos técnicos obligatorios

| Enunciado | Cómo se cumple | Requisitos |
| --- | --- | --- |
| Jetpack Compose | Toda la interfaz en composables | RNF-02 |
| Material 3 | `MaterialTheme`, `Scaffold`, `NavigationBar`, `Card`, `Button`, `Switch`, `ModalBottomSheet` | RNF-02, RNF-13 |
| Navigation Compose con al menos 5 destinos | 7 destinos: Login, Registro, Inicio, Club, Detalle, Estadísticas y Perfil (TT-07) | RF-11 |
| Paso de parámetros entre pantallas | `zonaId` en la ruta del Detalle, con rutas `@Serializable` (D9) | RF-11 |
| Gestión correcta del estado | `StateFlow` en los ViewModels y `collectAsStateWithLifecycle` | RNF-05 |
| Lista con `LazyColumn`, `LazyRow` o `Grid` | `LazyRow` de zonas en Inicio; `LazyColumn` del historial | RF-07, RF-16 |
| Arquitectura MVVM y uso de ViewModel | `AuthViewModel` y `ClubViewModel` | RNF-03 |
| Patrón Repository | `AuthRepository` y `ClubRepository` como únicos accesos a Firebase | RNF-03 |
| Persistencia con Room o Firebase | Firebase Auth y Cloud Firestore (D3) | RNF-06, RNF-07 |
| Inyección de dependencias | Hilt | RNF-04 |
| Gestión de permisos | `POST_NOTIFICATIONS` en Android 13 o superior, con flujo de denegación | RF-18 |
| Interfaz adaptativa | Barra o rail según el ancho; lista y detalle en tablet | RNF-11 |
| Al menos dos funcionalidades avanzadas | Notificaciones (WorkManager) y gráficos (`Canvas`); cámara de reserva (D4) | RF-16, RF-17, RF-24 |
