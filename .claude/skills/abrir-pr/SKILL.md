---
name: abrir-pr
description: Hace los commits pendientes, sube la rama y abre la pull request con la plantilla y las convenciones del equipo (Conventional Commits con el ID del issue, Closes o Refs, revisor según el área). Usar cuando digan "abre la PR", "sube esto" o al terminar una historia.
argument-hint: "[ID del issue, p. ej. HU-05]"
---

# Abrir una pull request

Estado actual de la rama:

!`git branch --show-current`

!`git status --short`

## Pasos

1. **Rama.** Si estás en `main`, para: crea antes `feature/<ID>-<descripcion-corta>` con `git switch -c`. El ID sale del argumento ($ARGUMENTS) o del nombre de la rama; si no está claro, pregúntalo.
2. **Issue.** Busca el número del issue con `gh issue list -R gguillex/practica-final-android --search "<ID> in:title"` y lee sus criterios de aceptación con `gh issue view <n>`.
3. **Comprobaciones.** Si hay código Kotlin en el cambio, ejecuta `./gradlew testDebugUnitTest lintDebug`. Si algo falla, arréglalo o avisa antes de seguir; no abras una PR en rojo.
4. **Commits.** Agrupa los cambios pendientes en commits pequeños, uno por paso lógico (modelo, repositorio, ViewModel, pantalla…):
   - Formato: `tipo(<ID>): descripción en español, en imperativo y minúscula`. Tipos: `feat`, `fix`, `refactor`, `test`, `docs`, `chore`, `build`, `ci`.
   - Cuerpo opcional explicando el porqué, no el qué.
   - Sin líneas `Co-Authored-By` ni menciones a Claude.
   - No incluyas `mi-planificacion.md`, `local.properties`, keystores ni archivos de `build/`.
5. **Push.** `git push -u origin <rama>`. Nunca a `main` ni con `--force`.
6. **PR.** Escribe el cuerpo siguiendo `.github/pull_request_template.md` en un archivo temporal y ábrela con `gh pr create --base main --title "<primer commit o resumen>" --body-file <archivo>`:
   - **Historia:** `Closes #n` si al fusionarla se cumple el criterio de aceptación; `Refs #n` si no (por ejemplo, si falta una aprobación del equipo).
   - **Qué cambia:** 2 o 3 líneas sobre lo que hace ahora la app y qué capas se han tocado.
   - **Cómo probarlo:** pasos concretos en el emulador, incluido el caso de error.
   - **Definition of Done:** marca solo lo que se haya comprobado de verdad.
   - Sin "Generated with Claude Code" ni atribución.
7. **Revisor.** Propón quién debería revisarla: alguien que no la haya programado, mejor el guardián del área (ver la tabla de equipo de `CLAUDE.md`). Pregunta antes de pedírsela con `gh pr edit <n> --add-reviewer <usuario>`.
8. Muestra el enlace de la PR y recuerda que no se fusiona hasta que la apruebe un compañero.
