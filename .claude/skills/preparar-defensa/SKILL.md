---
name: preparar-defensa
description: Prepara al usuario para la entrevista de enero haciéndole preguntas de examen sobre un archivo, una historia o una capa del proyecto, y corrigiendo sus respuestas. Usar cuando digan "pregúntame sobre...", "prepárame la defensa" o antes de cerrar una historia.
---

# Preparar la defensa

Argumento opcional: un archivo, una historia (`HU-05`) o un tema (`navegación`, `Hilt`, `Firestore`). Si falta,
elige algo que el usuario haya programado según `git log --author`.

1. Lee el código implicado.
2. Haz **una pregunta cada vez**, como lo haría el profesor, de más general a más concreta:
   - Qué hace esta pieza y dónde encaja en UI → ViewModel → Repository → Firebase.
   - Por qué se hizo así y no de otra forma (StateFlow frente a una variable, transacción frente a dos escrituras...).
   - Qué pasa en un caso límite (sin internet, permiso denegado, saldo insuficiente, rotación de pantalla).
   - Qué parte hizo la IA y qué se cambió (comprueba `docs/uso-ia.md`).
3. Espera la respuesta del usuario. No des la solución antes de que conteste.
4. Corrige la respuesta: qué estaba bien, qué faltaba y una versión corta (2 o 3 frases) para decir en la entrevista.
5. Tras 5 preguntas, resume los puntos débiles y propón qué repasar.
