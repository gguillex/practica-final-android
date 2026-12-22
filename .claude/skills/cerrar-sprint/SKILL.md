---
name: cerrar-sprint
description: Prepara la review y la retrospectiva de un sprint a partir del tablero de GitHub Projects y del historial de Git, y lo guarda en docs/sprints/. Usar cuando el Scrum Master diga "cierra el sprint 2", "prepara la review" o "resumen del sprint".
argument-hint: "[número de sprint]"
disable-model-invocation: true
---

# Cerrar un sprint

Sprint: **$ARGUMENTS**. Si falta, pregúntalo.

## Datos

1. Elementos del tablero con su estado, responsable, puntos y sprint:

   ```bash
   gh project item-list 2 --owner gguillex --limit 200 --format json
   ```

   Quédate con los que tienen `sprint.title == "Sprint $ARGUMENTS"`.
2. PRs fusionadas y abiertas del sprint: `gh pr list -R gguillex/practica-final-android --state all --limit 100 --json number,title,author,state,mergedAt,reviews`.
3. Commits por persona: `git log --since=<inicio del sprint> --until=<fin> --pretty='%an|%s' main`. Las fechas salen del campo `sprint` del tablero (`startDate` y `duration`).
4. Problemas anotados en `docs/problemas.md` durante el sprint.

## Documento

Crea `docs/sprints/sprint-$ARGUMENTS.md` con:

1. **Objetivo del sprint** (de `docs/planificacion.md`) y si se ha cumplido.
2. **Terminado:** tabla de issues en "Hecho" con responsable, puntos y PR.
3. **No terminado:** issues que no están en "Hecho", con su estado y una propuesta: pasar al siguiente sprint, dividir o recortar según MoSCoW (el MVP nunca se recorta).
4. **Velocidad:** puntos planificados frente a puntos terminados, en total y por persona.
5. **Revisión de código:** PRs fusionadas y quién revisó cada una. Avisa si alguna se fusionó sin revisión de otra persona.
6. **Para la demo:** qué enseñar en el emulador en 15 minutos, en orden.
7. **Retrospectiva:** plantilla con *qué fue bien*, *qué mejorar* y *acciones para el próximo sprint*, con los problemas del sprint como punto de partida. Deja las respuestas para que las rellene el equipo; no las inventes.

## Al terminar

- Muestra un resumen de 5 líneas.
- No muevas issues en el tablero ni cierres nada: propón los cambios y deja que el equipo los decida en la reunión.
- Este documento alimenta el apartado "División del trabajo" de la memoria.
