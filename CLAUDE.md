# [Nombre del proyecto]

<!--
PLANTILLA. Se rellena entre los cuatro en la reunión de arranque (tarea AN-07).
Cómo escribirlo:
- Claude carga este archivo en cada sesión: cuanto más corto y concreto, mejor (orientativo: menos de 150 líneas).
- Frases imperativas y comprobables ("Usa StateFlow en los ViewModels"), no deseos ("intenta que el código sea limpio").
- Solo lo que Claude no puede deducir leyendo el código. No copies el código ni la documentación entera:
  enlázala con @ruta/al/archivo.md para que se cargue cuando haga falta.
- Borra estos comentarios y los ejemplos entre corchetes al rellenarlo.
-->

## Proyecto

<!-- 2 o 3 líneas: qué es la app, para qué asignatura y quién forma el equipo. -->

[Descripción breve]

- Enunciado: [ruta al PDF]
- Plan / requisitos: [ruta o enlace]
- Backlog: [enlace al tablero o documento]

## Reglas de trabajo con Claude

<!--
Cómo queréis que Claude trabaje con vosotros. Pensad en la defensa oral: todo el código debe poder explicarse.
Ejemplos de temas: trabajar por historias o por capas, explicar antes de escribir código, librerías permitidas,
qué hacer si algo no se entiende, registro del uso de la IA, qué no debe tocar nunca.
-->

- [Regla 1]
- [Regla 2]

## Stack

<!-- Tecnologías y versiones decididas. Solo nombres, sin explicar qué son. -->

- Lenguaje y UI: [ ]
- Navegación: [ ]
- Estado y arquitectura: [ ]
- Inyección de dependencias: [ ]
- Persistencia: [ ]
- Funcionalidades avanzadas: [ ]
- minSdk / targetSdk: [ ]

## Arquitectura

<!--
Las capas, qué puede hacer cada una y qué NO puede hacer. Las prohibiciones son lo más útil para Claude.
Añadid el árbol de paquetes cuando exista. Si se hace largo, movedlo a docs/arquitectura.md y enlazadlo aquí.
-->

[Capas y responsabilidades]

```
[árbol de paquetes]
```

## Convenciones

<!-- Nombres (idioma, sufijos como Screen / ViewModel / Repository), textos en strings.xml, recursos, accesibilidad... -->

- [Convención 1]

## Git

<!-- Ramas, formato de commits, PRs y revisiones. Lo que Claude debe respetar al hacer commits. -->

- Ramas: [ ]
- Commits: [ ]
- PRs: [ ]

## Comandos

<!-- Los comandos exactos para compilar, probar y pasar el lint. Rellenar cuando exista el proyecto. -->

```bash
[compilar]
[tests]
[lint]
```

## Definition of Done

<!-- Copiad la DoD acordada en el documento de metodología: Claude la comprobará antes de dar algo por terminado. -->

1. [ ]

## Documentación relacionada

<!-- Enlaces con @ a los documentos que Claude debe leer solo cuando los necesite. Ejemplos: -->
<!-- @docs/arquitectura.md  @docs/decisiones.md  @docs/uso-ia.md -->
