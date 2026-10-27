# Club de Pádel Idle: metodología, reparto y backlog

27 oct 2026 · Guillermo

> Copia exportada del documento en línea: https://claude.ai/artifact/5DMfdBBsuEVrJtQJmr7SpY
> Si se cambia uno, hay que actualizar el otro (o decidir en la reunión cuál es la versión oficial).

## Metodología

Trabajamos con **Scrum** como marco y añadimos tres prácticas de **Extreme Programming (XP)**: propiedad colectiva del código, programación en parejas y revisión de código. Las tareas se reparten en **historias verticales** (cada una va de la pantalla a Firestore) que **rotan** entre los cuatro en cada sprint.

| Elemento       | Cómo lo aplicamos                                                                         |
| -------------- | ----------------------------------------------------------------------------------------- |
| Sprints        | 1 semana, de lunes a domingo: con la entrega el 8 de diciembre no caben sprints de 2      |
| Product Owner  | Guillermo: prioriza el backlog y acepta las historias                                     |
| Scrum Master   | Rota cada sprint: S1 Abel, S2 Alejandro, S3 Juanmi, S4 Guillermo, S5 Abel                 |
| Planning       | Lunes, 30 min: se eligen historias y se estiman con Planning Poker                        |
| Daily          | Mensaje en el grupo: qué hice, qué haré, qué me bloquea                                   |
| Review + retro | Fin de sprint: demo en el emulador (15 min) y retrospectiva (10 min)                      |
| Prioridad      | MoSCoW: Must = MVP, Should = segundo nivel, Could = si sobra tiempo, Won't = vías futuras |
| Estimación     | Story points en Fibonacci (1, 2, 3, 5, 8); más de 8 se divide                             |
| Tablero        | GitHub Projects: Backlog → Ready → En curso → En revisión → Hecho                         |
| Ramas          | `feature/HU-05-recoger-caja`, PR a `main` protegida, Conventional Commits                 |

**Definition of Ready** (una historia puede entrar al sprint si):

- Tiene criterios de aceptación y estimación.
- Sus dependencias están en `main` o en el mismo sprint con fecha.

**Definition of Done** (una historia está terminada si):

- Compila y pasa los tests y el lint en GitHub Actions.
- Una PR la ha aprobado alguien que no la ha programado.
- Se ha probado en el emulador, incluido el caso de error.
- No tiene textos fijos: todo en `strings.xml`.
- Está anotada en `docs/problemas.md` y en `docs/uso-ia.md` si se usó IA.

## Reparto rotativo

Cada historia tiene un único responsable, pero a lo largo de los sprints los cuatro pasáis por Compose, ViewModel, Repository, Firebase y Hilt. La carga queda entre 25 y 30 puntos por persona; el detalle de cada historia está en el backlog. Con sprints de una semana son 6 a 8 puntos por persona y semana: es exigente, así que lo primero que se recorta es la animación (HU-20) y los tests de UI (TT-15).

| Sprint    | Guillermo                      | Abel                                         | Alejandro                         | Juanmi                                   |
| --------- | ------------------------------ | -------------------------------------------- | --------------------------------- | ---------------------------------------- |
| 0         | Repo y tablero (2), visión, requisitos y configuración de Claude | Hoja de equilibrado (2), modelo de datos | Wireframes (3), estilo visual | Proyecto Firebase (1), navegación y arquitectura |
| 1         | Proyecto base + navegación (6) | `ReglasJuego` + reglas de Firestore (6)      | Login, cerrar sesión, tema M3 (6) | Registro + CI (7)                        |
| 2         | Recoger caja + Perfil (8)      | `ClubRepository` + caja pendiente (6)        | Mejorar zona + estados de UI (7)  | Inicio + Detalle (8)                     |
| 3         | Gráfico + panel de mejora (8)  | Notificación + permiso (7)                   | Historial + imágenes (6)          | Escena del club (8)                      |
| 4         | Adaptativo + README (5)        | Animaciones, velocidad demo, tests de UI (6) | Sin conexión (3)                  | Lista y detalle + tests de ViewModel (6) |
| **Total** | **29**                         | **27**                                       | **25**                            | **30**                                   |

Entre paréntesis, los story points.

**Capas que toca cada uno:**

| Persona   | UI (Compose)                       | ViewModel          | Repository / Firebase                 | Infraestructura                 |
| --------- | ---------------------------------- | ------------------ | ------------------------------------- | ------------------------------- |
| Guillermo | Perfil, gráfico, panel, adaptativo | Estado de recoger  | Transacción de recoger                | Proyecto base, Hilt, navegación |
| Abel      | Animaciones, tests de UI           | Caja pendiente     | `ClubRepository`, reglas de Firestore | WorkManager, permisos           |
| Alejandro | Login, tema, estados de UI         | Mejorar zona       | Transacción de mejorar, historial     | Imágenes de la escena           |
| Juanmi    | Inicio, Detalle, escena            | Tests de ViewModel | Registro y creación del club          | Firebase, CI                    |

**Guardianes por área.** Vigilan la coherencia y revisan las PRs que tocan su área, pero no la programan solos:

- Arquitectura y Hilt: Guillermo.
- Datos, Firestore y reglas: Abel.
- UI, tema y accesibilidad: Alejandro.
- Calidad, tests y CI: Juanmi.

**Programación en parejas** en las piezas que más preguntarán en la defensa:

- Transacciones de recoger y mejorar (HU-05 y HU-06): Guillermo + Alejandro.
- Cálculo de la caja con la app cerrada (HU-04): Abel + Juanmi.
- Navegación con parámetro (TT-07 y HU-08): Guillermo + Juanmi.

**Regla de revisión:** cada PR la aprueba alguien que no ha trabajado en esa parte.

## Calendario

| Sprint | Fechas         | Objetivo                       | Hito                                         |
| ------ | -------------- | ------------------------------ | -------------------------------------------- |
| 0      | 27 oct – 1 nov | Preparación, análisis y diseño |                                              |
| 1      | 2 – 8 nov      | Base y login                   | Base en `main` el 4 nov                      |
| 2      | 9 – 15 nov     | MVP jugable                    | **MVP cerrado el 15 nov**                    |
| 3      | 16 – 22 nov    | Avanzadas y escena             |                                              |
| 4      | 23 – 29 nov    | Adaptativo y pulido            | Congelación de funcionalidades el 29 nov     |
| 5      | 30 nov – 8 dic | Memoria y entrega              | Entrega del PDF el 8 dic (por confirmar, D1) |

Son cinco sprints de una semana hasta el 29 de noviembre y una sexta semana para la memoria y la entrega del 8 de diciembre; la defensa sigue en enero. Si falta tiempo, se recortan primero los elementos *Could* y después los *Should*; el MVP nunca.

## Reunión de arranque

La reunión de arranque es lo primero del Sprint 0: antes de escribir código, los cuatro acordáis qué aplicación vais a construir. Se revisa el plan de Abel y se acepta, se cambia o se descarta, pero no se empieza otra idea desde cero, porque la entrega es el 8 de diciembre. Lo que se decida aquí se pasa a limpio en las tareas del Sprint 0 del backlog (AN-01 a AN-08 y TT-01 a TT-05).

**Agenda (2 h 30 min):**

1. Antes de la reunión: cada uno lee el plan de Abel y apunta qué querría pedirle a Claude.
2. Visión, 20 min: ¿os convence el club de pádel idle? ¿Cómo se llama el juego?
3. Requisitos, 30 min: repasar pantallas y funcionalidades y decidir qué es Must, Should y Could.
4. Bocetos en directo, 30 min: Inicio, Club y Detalle en papel o en Figma.
5. Decisiones, 20 min: cerrar D1–D10, empezando por la fecha de entrega.
6. Uso de Claude, 30 min: decidir entre los cuatro qué se pone en cada archivo y qué reglas de uso de la IA se siguen.
   - `CLAUDE.md`: rellenar la plantilla de la raíz del repo.
   - `.claude/settings.json`: qué comandos se permiten sin preguntar, cuáles se prohíben y si hay hooks (por ejemplo, lint tras cada edición).
   - `.claude/skills/`: qué skills se quedan de las tres de ejemplo y si se crea alguna más.
   - `.claude/agents/`: si hace falta algún subagente, como un revisor de arquitectura.
   - `.mcp.json`: si se conecta GitHub y, si hace falta, Firebase.
   - `CLAUDE.md` en subcarpetas: si alguna carpeta necesita reglas propias.
   - `docs/`: qué documentos técnicos se mantienen (arquitectura, decisiones en formato ADR, requisitos, uso de la IA).
   - `.github/pull_request_template.md`: la plantilla de PR con la Definition of Done.
   - Integración de Claude con GitHub (`/install-github-app`): si se usa para revisar PRs.
   - Preferencias personales: cada uno decide su `~/.claude/CLAUDE.md`, que no se comparte.
7. Reparto, 20 min: confirmar quién hace qué en el Sprint 1.

**Preguntas que la reunión debe responder:**

- [ ] ¿Mantenemos el pádel o cambiamos de temática?
- [ ] ¿Cómo se llama el juego?
- [ ] ¿Qué ve el jugador nada más abrir la app?
- [ ] ¿Cuántas zonas y niveles hay? ¿Nos valen los números del plan?
- [ ] ¿Qué estilo visual queremos?
- [ ] ¿Qué dos funcionalidades avanzadas usamos y cuál es la de reserva?
- [ ] ¿Qué queda fuera seguro? ¿Y qué reglas seguimos al usar Claude?

Los apartados "Introducción" y "Diseño de la aplicación" de la memoria salen casi directamente de esta reunión y de las tareas AN del Sprint 0.

## Backlog

El backlog tiene 51 elementos: historias de usuario (**HU**), que aportan algo visible al jugador, tareas técnicas (**TT**) y tareas de análisis y diseño (**AN**). Cada fila se convierte en un issue de GitHub Projects con sus etiquetas de MoSCoW y puntos. Los criterios de aceptación siguen el formato *Dado / Cuando / Entonces*.

### Sprint 0 · 27 oct – 1 nov · Análisis, diseño y preparación

Empieza con la reunión de arranque. Las tareas AN no se estiman en puntos: tienen como límite el domingo 1 de noviembre, y el lunes 2 empieza el código.

| ID | Elemento | MoSCoW | Pts | Responsable | Criterio de aceptación |
| --- | --- | --- | --- | --- | --- |
| AN-01 | Visión y alcance: qué es el juego, para quién, qué entra y qué no (una página) | Must | – | Guillermo | Aprobada por los cuatro en la reunión |
| AN-02 | Requisitos funcionales y no funcionales con su prioridad MoSCoW | Must | – | Guillermo | En `docs/requisitos.md` |
| AN-03 | Flujo de navegación de las 7 pantallas | Must | – | Juanmi | Diagrama en `docs/diseno.md` |
| AN-04 | Estilo visual: nombre del juego, paleta, tipografía y prueba piloto de 2 imágenes | Must | – | Alejandro | Junto a los wireframes (TT-03) |
| AN-05 | Modelo de Firestore y fórmulas revisados con la hoja de equilibrado (TT-04) | Must | – | Abel | En `docs/datos.md` |
| AN-06 | Arquitectura: paquetes, ViewModels y repositorios | Must | – | Juanmi | En `docs/arquitectura.md` y en `CLAUDE.md` |
| AN-07 | `CLAUDE.md` y resto de la configuración de Claude (settings, skills, agentes, MCP, plantilla de PR), según lo decidido en la reunión | Must | – | Guillermo | En la raíz del repo |
| AN-08 | Backlog reajustado según lo decidido | Must | – | Todos | Issues creados en GitHub Projects |
| TT-01 | Crear el repo, proteger `main`, plantillas de issue y PR, tablero | Must | 2 | Guillermo | Un push directo a `main` se rechaza |
| TT-02 | Proyecto Firebase con Auth (email) y Firestore, los cuatro como miembros | Must | 1 | Juanmi | Los cuatro entran en la consola |
| TT-03 | Wireframes de las 7 pantallas en móvil y tablet | Must | 3 | Alejandro | Aprobados en la review del sprint 0 |
| TT-04 | Hoja de cálculo que simula la primera semana de juego con las fórmulas | Should | 2 | Abel | Muestra cuánto tarda cada mejora; los valores se ajustan en `ReglasJuego` |
| TT-05 | Cerrar las decisiones D1–D10 | Must | – | Todos (decide Guillermo) | Anotadas en `docs/decisiones.md` |

### Sprint 1 · 2 – 8 nov · Base y autenticación

TT-06 bloquea a todos: debe estar en `main` el 4 de noviembre. Hasta entonces, Abel trabaja en `ReglasJuego` (Kotlin puro) y los demás en sus pantallas con datos falsos.

| ID | Elemento | MoSCoW | Pts | Responsable | Criterio de aceptación |
| --- | --- | --- | --- | --- | --- |
| TT-06 | Proyecto base: Compose, M3, Hilt, Firebase, `libs.versions.toml`, paquete propio | Must | 3 | Guillermo | La app arranca y Hilt inyecta `FirebaseAuth` |
| TT-07 | `NavHost` con 7 rutas *type-safe* y barra inferior | Must | 3 | Guillermo | Se navega entre las 7 pantallas vacías |
| TT-08 | `ReglasJuego` con tests unitarios | Must | 5 | Abel | Tests de ingresos, coste, tope, pendiente, aspecto, pistas y visitantes en verde |
| TT-09 | Reglas de seguridad de Firestore versionadas en el repo | Must | 1 | Abel | Un usuario no puede leer `users/{otroUid}` |
| HU-01 | Como jugador, quiero registrarme con email, contraseña y nombre del club para empezar a jugar | Must | 5 | Juanmi | Dado un email nuevo, cuando me registro, entonces se crea el club con 100 monedas y 5 zonas en nivel 1, entro en Inicio y Atrás no vuelve al registro. Email repetido: mensaje de error |
| HU-02 | Como jugador, quiero iniciar sesión y que la app me recuerde | Must | 3 | Alejandro | Dado que tengo cuenta, cuando inicio sesión, entonces entro en Inicio, y al reabrir la app sigo dentro. Contraseña errónea: mensaje de error |
| HU-03 | Como jugador, quiero cerrar sesión | Must | 1 | Alejandro | Vuelvo a Login y Atrás no me devuelve a Inicio |
| TT-10 | Tema de Material 3 con la paleta del juego | Must | 2 | Alejandro | Colores en el tema, modo claro y oscuro |
| TT-11 | GitHub Actions: build, tests y lint en cada PR | Should | 2 | Juanmi | Una PR con un test roto no se puede fusionar |

### Sprint 2 · 9 – 15 nov · MVP jugable

TT-12 va primero porque HU-04, HU-05 y HU-07 dependen de él. Al cerrar este sprint el juego cumple ya todos los requisitos visuales obligatorios.

| ID | Elemento | MoSCoW | Pts | Responsable | Criterio de aceptación |
| --- | --- | --- | --- | --- | --- |
| TT-12 | `ClubRepository`: `observarClub()` y `observarZonas()` como `Flow` | Must | 3 | Abel | Un cambio hecho en la consola aparece en la app sin reiniciarla |
| HU-04 | Como jugador, quiero ver lo que ha ganado el club mientras la app estaba cerrada | Must | 3 | Abel (pareja: Juanmi) | Dada una última recogida hace 1 hora, cuando abro la app, entonces veo lo acumulado y el contador sube cada segundo sin pasar del tope |
| HU-05 | Como jugador, quiero recoger la caja | Must | 5 | Guillermo (pareja: Alejandro) | Cuando pulso Recoger, entonces el dinero sube lo pendiente, la caja vuelve a 0 y `ultimaRecogida` usa la hora del servidor. Dos pulsaciones rápidas no cobran dos veces |
| HU-06 | Como jugador, quiero mejorar una zona para ganar más | Must | 5 | Alejandro (pareja: Guillermo) | Con saldo suficiente, sube el nivel y se descuenta el coste. Sin saldo, el botón está desactivado. El saldo nunca es negativo |
| HU-07 | Como jugador, quiero ver en Inicio mi dinero, la caja y mis zonas | Must | 5 | Juanmi | Veo dinero, caja, jugadores en pista y las 5 zonas en un `LazyRow`; tocar una abre su detalle |
| HU-08 | Como jugador, quiero ver el detalle de una zona | Must | 3 | Juanmi | La ruta recibe `zonaId` y muestra nivel, ingresos, coste de la mejora y botón Mejorar |
| HU-09 | Estados de carga, éxito y error comunes a todas las pantallas | Must | 2 | Alejandro | Cada pantalla muestra un indicador al cargar y un mensaje si falla |
| HU-10 | Como jugador, quiero ver mi perfil y cerrar sesión desde él | Must | 3 | Guillermo | Veo el nombre del club y el botón de cerrar sesión; el interruptor de notificaciones llega con HU-14 |

### Sprint 3 · 16 – 22 nov · Avanzadas y escena

| ID | Elemento | MoSCoW | Pts | Responsable | Criterio de aceptación |
| --- | --- | --- | --- | --- | --- |
| HU-11 | Guardar lo ganado en cada recogida en el historial | Should | 3 | Alejandro | Dos recogidas el mismo día suman en `historial/{fecha}`, en total y por zona |
| HU-12 | Como jugador, quiero ver mis ingresos de los últimos 7 días | Should | 5 | Guillermo | Gráfico de barras con `Canvas`, reparto por zona y lista diaria; los días sin recogida salen a 0 |
| HU-13 | Como jugador, quiero un aviso cuando la caja esté llena | Should | 5 | Abel | Al recoger se programa un único aviso (`REPLACE`); con la velocidad de demo llega cuando toca |
| HU-14 | Pedir `POST_NOTIFICATIONS` desde el interruptor del perfil | Should | 2 | Abel | Si deniego el permiso, el interruptor queda desactivado y un texto explica cómo activarlo |
| HU-15 | Como jugador, quiero ver mi club en una escena 2D | Should | 8 | Juanmi | Las 5 zonas en su hueco en móvil y tablet; pistas = min(nivel, 6); aspecto según el nivel; vista previa no interactiva en Inicio |
| HU-16 | Panel de mejora al tocar un edificio (`ModalBottomSheet`) | Should | 3 | Guillermo | Llama a la misma `mejorarZona()` que el Detalle |
| TT-13 | Generar, recortar y exportar las 16 imágenes de la escena | Should | 3 | Alejandro | WebP con transparencia en `drawable-nodpi`; prompts en `docs/uso-ia.md` |

### Sprint 4 · 23 – 29 nov · Adaptativo y pulido

El 29 de noviembre se congelan las funcionalidades: después solo se corrigen errores.

| ID | Elemento | MoSCoW | Pts | Responsable | Criterio de aceptación |
| --- | --- | --- | --- | --- | --- |
| HU-17 | Barra inferior en Compact y rail en Medium y Expanded | Should | 3 | Guillermo | Probado en móvil, tablet y con rotación |
| HU-18 | Lista y detalle a la vez en Expanded | Should | 3 | Juanmi | En tablet, tocar una zona muestra su detalle a la derecha sin navegar |
| HU-19 | Comportamiento sin conexión | Must | 3 | Alejandro | En modo avión la app no se cierra y muestra un aviso claro |
| HU-20 | Animación al recoger (moneda que sube) | Could | 3 | Abel | Se ve en la demo sin bloquear la interfaz |
| HU-21 | Factor de velocidad x60 para la demo | Should | 1 | Abel | Constante en `ReglasJuego`, desactivada en la versión normal |
| TT-14 | Tests de ViewModel con repositorios falsos | Should | 3 | Juanmi | Tests de `ClubViewModel` y `AuthViewModel` en verde |
| TT-15 | 2 o 3 tests de UI (login, recoger) | Should | 2 | Abel | Pasan en el emulador |
| TT-16 | README con capturas, cómo ejecutar y arquitectura | Must | 2 | Guillermo | Un compañero ejecuta la app siguiendo solo el README |

### Sprint 5 · 30 nov – 8 dic · Memoria y entrega

| ID | Elemento | Responsable |
| --- | --- | --- |
| TT-17 | Memoria: Introducción y Diseño de la aplicación | Alejandro |
| TT-18 | Memoria: Base de datos y Desarrollo | Abel |
| TT-19 | Memoria: División del trabajo, Problemas, Puntos fuertes y débiles | Juanmi |
| TT-20 | Memoria: Conclusiones, Uso de la IA y maquetación del PDF | Guillermo |
| TT-21 | Vídeo de respaldo de la demo y cuenta preparada | Juanmi |
| TT-22 | Guion, ensayo cronometrado y ronda de preguntas cruzadas (en enero, antes de la defensa) | Todos |

## Fuera del MVP

Los elementos *Could* solo entran si el sprint 4 se cierra antes de tiempo; los *Won't* van a "Vías futuras" en la memoria. HU-22 es la reserva por si falla alguna de las dos funcionalidades avanzadas.

| ID | Elemento | MoSCoW | Pts | Nota |
| --- | --- | --- | --- | --- |
| HU-22 | Escudo del club con foto de la cámara | Could | 5 | Tercera funcionalidad avanzada de reserva; necesita permiso `CAMERA` |
| HU-23 | Ranking global por dinero total | Could | 5 | Obliga a cambiar las reglas de Firestore, que hoy solo dejan leer lo propio |
| HU-24 | Torneo de fin de semana con ingresos x2 | Won't | – | Vía futura |
| – | Recoger y mejorar validados en Cloud Functions | Won't | – | Cierra las trampas; vía futura |
| – | Reservas reales, multijugador, compras, colocación libre de edificios | Won't | – | Fuera de alcance desde el plan original |

## Decisiones pendientes

Se cierran en el sprint 0 (TT-05). El calendario ya asume la entrega el 8 de diciembre; si D1 da otra fecha, se reajusta.

| # | Decisión | Propuesta |
| --- | --- | --- |
| D1 | Fecha de entrega del PDF | Creemos que es el 8 de diciembre: confirmarlo con el profesor esta semana |
| D2 | Nombre del juego y paquete | Paquete propio, p. ej. `es.ucam.clubpadel`, en lugar de `com.example` |
| D3 | Room sí o no | Solo Firestore, con su caché offline; se justifica en la memoria |
| D4 | Funcionalidades avanzadas | Notificaciones + gráfico; cámara (HU-22) como reserva |
| D5 | Ranking global | Solo si sobra tiempo (HU-23) |
| D6 | Hora de la recogida | `FieldValue.serverTimestamp()` para evitar la trampa del reloj |
| D7 | `google-services.json` en el repo | Repo privado con el profesor invitado, o subirlo y documentarlo |
| D8 | Idioma de código y commits | Español en los dos, sin mezclar |
| D9 | Navegación | Navigation Compose 2.8+ con rutas `@Serializable` |
| D10 | Versiones de SDK | minSdk 26, targetSdk 35 |
