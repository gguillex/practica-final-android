---
name: implementar-historia
description: Implementa una historia o tarea del backlog (HU-xx o TT-xx) capa a capa, explicando cada paso, con rama, tests y PR. Usar cuando alguien del equipo diga "vamos con la HU-05", "implementa TT-08" o similar.
argument-hint: "[ID, p. ej. HU-05]"
---

# Implementar una historia del backlog

Historia: **$ARGUMENTS**. Si falta el ID, pregúntalo.

1. **Entender la historia.**
   - Busca el issue: `gh issue list -R gguillex/practica-final-android --search "$ARGUMENTS in:title"` y léelo con `gh issue view <n>`: historia, criterios de aceptación, dependencias y notas.
   - Comprueba que sus dependencias están en `main` (Definition of Ready). Si falta alguna, avisa antes de seguir: puede que haya que esperar o trabajar con datos falsos.
   - Comprueba en el tablero (`gh project item-list 2 --owner gguillex --format json`) quién es el responsable. Si no es quien te lo pide, avisa.
   - Resume en dos líneas qué se va a hacer y qué capas se tocan. Confirma antes de seguir.
2. **Rama.** Desde `main` actualizada (`git switch main && git pull`), crea `feature/$ARGUMENTS-<descripcion-corta>`.
3. **Capa a capa, de abajo arriba**, parando al final de cada una para explicar qué se ha hecho y por qué, con un commit por capa:
   1. Modelo y `ReglasJuego` (si aplica), con sus tests unitarios.
   2. Repository: la función y su manejo de errores (`Result` / `Flow`), y su enlace en Hilt si es nuevo.
   3. ViewModel: el `UiState` y los eventos nuevos, con su test si tiene lógica.
   4. UI: el composable, con textos en `strings.xml` y `contentDescription`. Para una pantalla nueva, sigue `/nueva-pantalla`.
   5. Navegación, si la historia añade una ruta o un parámetro.
4. **Verificar.** Ejecuta `./gradlew testDebugUnitTest lintDebug` y repasa cada criterio de aceptación uno por uno, diciendo cómo se cumple. Recuerda probar en el emulador el caso feliz y el de error, y la rotación.
5. **Problemas.** Si ha aparecido algún problema real (un error de Firebase, una API que no funcionaba como se esperaba), propón una entrada para `docs/problemas.md`.
6. **PR.** Sigue `/abrir-pr`.

Si en algún paso la persona no sabe explicar el código generado, para y explícalo o simplifícalo antes de continuar. Al final, ofrece `/preparar-defensa` sobre la historia.
