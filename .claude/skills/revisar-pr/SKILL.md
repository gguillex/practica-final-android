---
name: revisar-pr
description: Revisa una pull request del equipo como guardián de arquitectura (capas, Hilt, estado, navegación, Firestore, textos, tests y criterios de aceptación) y devuelve un informe con veredicto. Usar cuando digan "revisa la PR 60", "¿puedo aprobar esta PR?" o antes de pedir revisión de la propia.
argument-hint: "[número de PR]"
context: fork
agent: revisor-arquitectura
---

Revisa la pull request número $ARGUMENTS del repositorio `gguillex/practica-final-android`.

Si no se ha indicado número, revisa los cambios de la rama actual respecto a `main` (`git diff main...HEAD`).

Sigue el proceso y el formato de informe de tus instrucciones de revisor de arquitectura. No publiques nada en GitHub: devuelve solo el informe.
