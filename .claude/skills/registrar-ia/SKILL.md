---
name: registrar-ia
description: Añade una entrada al registro de uso de la IA (docs/uso-ia.md), que alimenta el apartado obligatorio "Uso de la IA" de la memoria. Usar al terminar una tarea en la que Claude haya generado o modificado código, o cuando el usuario diga "registra esto".
---

# Registrar el uso de la IA

1. Lee `docs/uso-ia.md`. Si no existe, créalo con la cabecera de la tabla de abajo.
2. Pregunta al usuario, si no está claro por la conversación:
   - Quién del equipo ha trabajado (Guillermo, Abel, Alejandro o Juanmi).
   - Qué ha hecho con la respuesta: aceptada tal cual, modificada (qué cambió) o descartada (por qué).
   - Qué ha aprendido.
3. Añade una fila al final de la tabla, sin tocar las anteriores:

   | Fecha | Persona | Historia | Qué se pidió | Qué se hizo con la respuesta | Qué se aprendió |

   - Fecha en formato `AAAA-MM-DD`.
   - "Qué se pidió" en una frase concreta ("ClubRepository que observe las zonas como Flow"), no "ayuda con el código".
   - Sé honesto: si se aceptó sin cambios, se dice así.
4. Si se generaron imágenes, anota también la herramienta, el prompt final y cuántos intentos hicieron falta.
5. Muestra la fila añadida al usuario.
