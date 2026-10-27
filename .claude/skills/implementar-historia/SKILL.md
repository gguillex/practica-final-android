---
name: implementar-historia
description: Implementa una historia o tarea del backlog (HU-xx o TT-xx) capa a capa, explicando cada paso, con rama, tests y PR. Usar cuando alguien del equipo diga "vamos con la HU-05", "implementa TT-08" o similar.
---

# Implementar una historia del backlog

Argumento: el ID de la historia (por ejemplo `HU-05`). Si falta, pregúntalo.

1. **Entender la historia.** Pide al usuario el texto y los criterios de aceptación de la historia (están en el
   documento del backlog enlazado en `CLAUDE.md`) si no los ha dado. Resume en dos líneas qué se va a hacer y
   qué capas toca. Confirma antes de seguir.
2. **Rama.** Comprueba que no estás en `main` y crea `feature/<ID>-<descripcion-corta>` desde `main` actualizada.
3. **Capa a capa, de abajo arriba**, parando al final de cada una para explicar qué se ha hecho y por qué:
   1. Modelo y `ReglasJuego` (si aplica), con sus tests unitarios.
   2. Repository: la función y su manejo de errores (`Result` / `Flow`).
   3. ViewModel: el `UiState` y el evento nuevo.
   4. UI: el composable, con textos en `strings.xml` y `contentDescription`.
   5. Navegación, si la historia añade una ruta o un parámetro.
4. **Verificar.** Ejecuta `./gradlew test` y `./gradlew lint` y comprueba cada criterio de aceptación.
   Recuerda al usuario probar en el emulador el caso feliz y el de error.
5. **Registrar.** Invoca `/registrar-ia` con lo que se ha hecho en esta historia.
6. **Commits y PR.** Commits pequeños con `tipo(<ID>): descripción`. Abre la PR con `gh pr create`, con los
   criterios de aceptación como checklist, y pide revisión a un compañero que no haya trabajado en ella.

Si en algún paso el usuario no sabe explicar el código generado, para y explícalo o simplifícalo antes de continuar.
