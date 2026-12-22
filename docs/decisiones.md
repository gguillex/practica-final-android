# Decisiones del proyecto

Registro de las decisiones técnicas y de organización del proyecto (TT-05 #16). Cada decisión sigue un formato ADR reducido: contexto, decisión, alternativas descartadas y consecuencias. Decide el Product Owner (Guillermo) tras escuchar al equipo.

Estados posibles: **Propuesta** (pendiente de confirmar), **Aceptada** o **Sustituida por Dxx** (una decisión aceptada no se borra: se sustituye por otra nueva).

## Resumen

| # | Decisión | Estado |
| --- | --- | --- |
| D1 | Entrega del PDF al cierre del Sprint 5 | Propuesta |
| D2 | Nombre provisional "Club de Pádel Idle" y paquete `es.ucam.clubpadel` | Propuesta |
| D3 | Solo Firestore, sin Room | Propuesta |
| D4 | Funcionalidades avanzadas: notificaciones y gráficos; cámara de reserva | Propuesta |
| D5 | Ranking global solo si sobra tiempo | Propuesta |
| D6 | Hora de la recogida con `FieldValue.serverTimestamp()` | Propuesta |
| D7 | Repo privado durante el desarrollo, público al final; `google-services.json` en el repo | Propuesta |
| D8 | Español en código y commits | Propuesta |
| D9 | Navigation Compose con rutas `@Serializable` | Propuesta |
| D10 | minSdk 26; compileSdk y targetSdk 37 | Propuesta |

---

## D1 · Fecha de entrega

- **Contexto:** el enunciado pide una única entrega: un PDF con la memoria y el enlace al repositorio. La defensa es en enero.
- **Decisión:** el PDF se entrega al cierre del Sprint 5. Las funcionalidades se congelan al cierre del Sprint 4; después solo se corrigen errores y se escribe la memoria. Fecha concreta de entrega: `[rellenar]`.
- **Consecuencias:** si falta tiempo se recorta primero lo *Could* y después lo *Should*; el MVP nunca.

## D2 · Nombre del juego y paquete

- **Contexto:** la plantilla de Android Studio propone `com.example`, que queda poco profesional y puede chocar con otras apps instaladas en el emulador.
- **Decisión:** paquete `es.ucam.clubpadel`. El nombre visible del juego es provisionalmente "Club de Pádel Idle"; el definitivo sale de AN-04 (Alejandro) y solo cambia `app_name` en `strings.xml`, no el paquete.
- **Alternativas:** `com.example.clubpadel` (descartada por lo anterior).
- **Consecuencias:** el paquete debe coincidir con el registrado en la app Android del proyecto de Firebase (TT-02); cambiarlo después obliga a regenerar `google-services.json`.

## D3 · Room sí o no

- **Contexto:** el enunciado pide persistencia con Room y/o Firebase "según la naturaleza de la aplicación". Los datos del club viven en el servidor y la recogida y la mejora necesitan transacciones.
- **Decisión:** solo Cloud Firestore, apoyándose en su caché sin conexión, que viene activada por defecto en Android.
- **Alternativas:** Room como caché local sincronizada con Firestore (descartada: duplica el modelo de datos y obliga a resolver conflictos de sincronización sin aportar nada que la caché de Firestore no dé ya).
- **Consecuencias:** HU-19 (sin conexión) se apoya en la caché de Firestore. En la memoria hay que justificar por qué no se usa Room.

## D4 · Funcionalidades avanzadas

- **Contexto:** el enunciado exige al menos dos funcionalidades avanzadas.
- **Decisión:** notificaciones con WorkManager (HU-13 y HU-14) y gráfico de ingresos con `Canvas` (HU-12). La cámara (HU-22, escudo del club) queda como reserva por si falla alguna de las dos.
- **Alternativas:** mapas o sensores (descartadas: no encajan con la temática).
- **Consecuencias:** las notificaciones obligan a pedir `POST_NOTIFICATIONS` en Android 13 o superior, lo que cubre también el requisito de gestión de permisos.

## D5 · Ranking global

- **Contexto:** un ranking obliga a leer datos de otros usuarios, y las reglas de Firestore (TT-09) solo dejan leer lo propio.
- **Decisión:** HU-23 queda como *Could*: solo entra si el Sprint 4 se cierra antes de tiempo.
- **Consecuencias:** si entra, hay que crear una colección pública aparte con solo nombre y dinero, y ampliar las reglas.

## D6 · Hora de la recogida

- **Contexto:** el dinero pendiente se calcula a partir de `ultimaRecogida`. Si se usa la hora del móvil, basta con adelantar el reloj para hacer trampa.
- **Decisión:** `ultimaRecogida` se escribe con `FieldValue.serverTimestamp()` dentro de la transacción de recoger (HU-05).
- **Alternativas:** hora del dispositivo (descartada por la trampa del reloj); Cloud Functions (fuera de alcance, vía futura).
- **Consecuencias:** el contador en pantalla sigue usando la hora local para avanzar cada segundo, pero lo que se cobra lo fija el servidor. Sigue habiendo trampas posibles desde el cliente; cerrarlas del todo requiere Cloud Functions y va a "Vías futuras".

## D7 · Visibilidad del repo y `google-services.json`

- **Contexto:** el repo es privado y sin GitHub Pro no se puede proteger `main`; el Student Developer Pack no se pudo conseguir. El profesor necesita abrir el enlace del repo que va en el PDF.
- **Decisión:**
  - El repo sigue privado durante el desarrollo. Al final, antes de entregar el PDF, se hace público y se protege `main` (TT-01 sigue En curso hasta entonces). Así el profesor no necesita invitación.
  - Mientras tanto, norma del equipo: nunca push directo a `main`; todo entra por rama y PR aprobada por alguien que no la ha programado.
  - `google-services.json` se sube al repo. No es una contraseña: identifica el proyecto de Firebase, y la seguridad la dan las reglas de Firestore (TT-09). Además, la clave de API de Android se restringe en Google Cloud al paquete y a los SHA-1 del equipo.
- **Alternativas:** no subir `google-services.json` (descartada: el build de GitHub Actions de TT-11 lo necesita y habría que guardarlo como secreto, y el profesor no podría compilar la app sin pedirlo); repo público desde ya (descartado por el equipo); invitar al profesor (innecesario si el repo acaba siendo público).
- **Consecuencias:** todo el historial de commits será público al final, así que nunca se suben contraseñas, claves privadas ni cuentas de prueba con datos reales; borrarlas después no sirve porque quedan en el historial. Antes de hacerlo público, se saca del repo el PDF del enunciado. Hay que quitar el comentario de `app/google-services.json` del `.gitignore` para que quede claro.

## D8 · Idioma del código y de los commits

- **Contexto:** mezclar idiomas en nombres de clases y mensajes dificulta leer el código.
- **Decisión:** español en identificadores propios (`ReglasJuego`, `observarClub()`, `mejorarZona()`), comentarios, documentación y commits. Las APIs de Android y Kotlin quedan como son (`ViewModel`, `LazyRow`…). En los commits, el tipo de Conventional Commits va en inglés porque es el estándar, y la descripción en español: `feat(HU-05): recoger la caja con una transacción`.
- **Consecuencias:** sufijos técnicos en inglés aceptados por convención: `ClubViewModel`, `ClubRepository`, `InicioScreen`.

## D9 · Navegación

- **Contexto:** el enunciado pide Navigation Compose con al menos cinco destinos y paso de parámetros.
- **Decisión:** Navigation Compose 2.8 o superior con rutas *type-safe*: cada destino es un `object` o una `data class` anotada con `@Serializable`. El Detalle recibe `zonaId` como propiedad de su ruta.
- **Alternativas:**
  - Rutas con `String` (`"detalle/{zonaId}"`): descartadas porque un error de escritura solo se descubre en ejecución.
  - Navigation 3 (`androidx.navigation3`), que es la que usa ya la plantilla oficial de arquitectura de Android: descartada porque en clase se ha visto `NavHost`, que es lo que pide el enunciado, y porque cambia el modelo (la pila de navegación es una lista que gestiona la propia app). Queda como vía futura.
- **Consecuencias:** hace falta el plugin `org.jetbrains.kotlin.plugin.serialization` en el proyecto base (TT-06). Versión: Navigation Compose 2.10.

## D10 · Versiones de SDK

- **Contexto:** hay que elegir el Android mínimo que soporta la app y el SDK con el que se compila.
- **Decisión:** `minSdk = 26` (Android 8.0): trae `java.time` sin *desugaring*, iconos adaptativos y cubre casi todos los dispositivos. `compileSdk = 37` y `targetSdk = 37` (Android 17), la API más alta que admite el Android Gradle Plugin 9.5 y la que usa la plantilla oficial de Android.
- **Alternativas:** `targetSdk = 35`, la propuesta del plan original (descartada: ya no es la última y Google Play exige ir subiéndola cada año).
- **Consecuencias:**
  - Al apuntar a Android 13 o superior, el permiso `POST_NOTIFICATIONS` se pide en tiempo de ejecución (HU-14).
  - Desde Android 15 la app se dibuja de borde a borde: cada pantalla debe respetar los *insets* (el `Scaffold` lo hace por nosotros).
  - Hace falta una versión reciente de Android Studio, con el SDK de la API 37 instalado.
