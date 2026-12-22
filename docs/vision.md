# Visión y alcance

AN-01 · Club de Pádel Idle

## El juego en una frase

Un juego *idle* para Android en el que diriges un club de pádel: sus zonas ganan dinero aunque la app esté cerrada, y vuelves para recoger la caja y mejorarlas.

## Para quién es

| Destinatario | Qué espera |
| --- | --- |
| Jugador ocasional | Partidas de un minuto varias veces al día: abrir, recoger, mejorar y cerrar. Sin tutoriales largos ni compras. |
| Profesor de la asignatura | Una app que cumpla cada requisito del enunciado, con una arquitectura limpia que el equipo sepa explicar en la defensa de enero. |

## Problema y propuesta

La práctica pide una aplicación de temática libre con login, registro, inicio, detalle, perfil y una pantalla de funcionalidades avanzadas. En muchas apps de práctica esas pantallas no tienen relación entre sí. En un juego *idle* cada pantalla tiene un papel en el bucle de juego:

1. **Inicio**: ves cuánto ha ganado el club y recoges la caja.
2. **Detalle de zona**: decides qué mejorar.
3. **Estadísticas**: compruebas qué zona rinde más (gráfico de 7 días).
4. **Perfil**: activas el aviso de "caja llena", que te hace volver.

El criterio que guía todo el proyecto es **menos funciones, pero sin errores**: el funcionamiento vale 3 de los 10 puntos y la defensa oral exige explicar cada pieza.

## Bucle de juego

1. El club tiene 5 zonas (pistas, cafetería, tienda, academia y recepción), y cada una tiene un nivel.
2. Las zonas generan monedas por segundo, también con la app cerrada.
3. La caja acumula hasta un tope que depende del nivel de recepción.
4. El jugador abre la app y recoge la caja.
5. Con ese dinero sube el nivel de una zona, que pasa a ganar más.
6. Si la caja se llena, una notificación le avisa para que vuelva.

## Qué entra

| Nivel | Contenido |
| --- | --- |
| **MVP** (*Must*) | Registro con creación del club, login y cierre de sesión; Inicio con la lista de zonas (`LazyRow`); recoger la caja; mejorar una zona; detalle con parámetro; perfil; datos en Firestore; estados de carga y error; comportamiento sin conexión. |
| **Segundo nivel** (*Should*) | Historial y gráfico de 7 días; notificación de caja llena con su permiso; escena 2D del club con panel de mejora; navegación adaptativa y lista y detalle a la vez en tablet; velocidad x60 para la demo; tests de ViewModel y de interfaz. |
| **Si sobra tiempo** (*Could*) | Animación al recoger; escudo del club con la cámara (reserva de funcionalidad avanzada); ranking global. |

## Qué no entra

- Reservas reales de pistas: las pistas generan dinero como si se alquilaran.
- Multijugador, compras con dinero real y colocar edificios libremente.
- Validar las operaciones en el servidor (Cloud Functions): se documenta como vía futura.

## Cómo sabremos que ha salido bien

- Un compañero que no ha programado una pantalla puede seguir el flujo completo (registrarse, recoger, mejorar, ver estadísticas y cerrar sesión) sin errores en móvil y en tablet.
- Cada requisito técnico del enunciado se puede señalar en el código (ver la trazabilidad en `docs/requisitos.md`).
- Cada miembro del equipo puede explicar en menos de dos minutos cualquier pieza que haya programado.
- El repositorio muestra una evolución por historias, con una PR revisada por cada una.

## Restricciones

- Android con Kotlin, Jetpack Compose y Material 3; arquitectura MVVM con Repository e inyección de dependencias con Hilt.
- Persistencia en Firebase (Auth y Cloud Firestore), sin Room (decisión D3).
- Equipo de cuatro personas en sprints de una semana, con una entrega en PDF y una defensa oral de 10 minutos.
