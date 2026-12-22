# Diseño

AN-03 · Pantallas, navegación y adaptación a cada tamaño de pantalla.

## Pantallas

| Pantalla | Ruta | Qué se hace en ella |
| --- | --- | --- |
| Login | `Rutas.Login` | Iniciar sesión o ir al registro |
| Registro | `Rutas.Registro` | Crear la cuenta y el club |
| Inicio | `Rutas.Inicio` | Ver el dinero, recoger la caja y elegir una zona |
| Club | `Rutas.Club` | Ver la escena 2D a pantalla completa y mejorar tocando un edificio |
| Detalle | `Rutas.Detalle(zonaId)` | Ver los números de una zona y mejorarla |
| Estadísticas | `Rutas.Estadisticas` | Ver los ingresos de los últimos 7 días |
| Ranking | `Rutas.Ranking` | Ver los 20 clubes que más han ganado, con el propio destacado |
| Perfil | `Rutas.Perfil` | Poner el escudo del club con la cámara, activar el aviso de caja llena y cerrar sesión |

## Navegación

```mermaid
flowchart TD
    Inicial{"¿Sesión guardada?"}
    Inicial -- no --> Login
    Inicial -- sí --> Inicio

    subgraph GrafoAuth
        Login <--> Registro
    end

    subgraph GrafoJuego
        Inicio <-- barra o rail --> Estadisticas["Estadísticas"]
        Inicio <-- barra o rail --> Perfil
        Estadisticas <-- barra o rail --> Perfil
        Inicio -- "Entrar al club" --> Club
        Inicio -- "tocar una zona (zonaId)" --> Detalle
        Club -- "Ver detalle (zonaId)" --> Detalle
        Estadisticas -- "Ver ranking" --> Ranking
    end

    Login -- "sesión iniciada" --> Inicio
    Registro -- "club creado" --> Inicio
    Perfil -- "cerrar sesión" --> Login
```

- Las rutas son tipos `@Serializable` (D9): una ruta mal escrita o un parámetro que falta no compilan.
- **Al entrar y al salir se limpia la pila** con `popUpTo` del grafo entero: Atrás no vuelve al Login después de entrar, ni al juego después de cerrar sesión.
- La barra guarda el estado de cada pestaña (`saveState` y `restoreState`) y deja Inicio en la base: Atrás desde una pestaña vuelve a Inicio.
- Club, Detalle y Ranking no están en la barra: tienen su propio botón para volver.
- Las pantallas no reciben el `NavController`, solo lambdas. Toda la navegación está en `ClubPadelNavHost`.

## Diseño adaptativo

| Ancho | Navegación | Inicio |
| --- | --- | --- |
| Compact (menos de 600 dp) | Barra inferior | Una columna; tocar una zona abre el Detalle |
| Medium (de 600 a 839 dp) | Rail lateral | Igual que en Compact |
| Expanded (840 dp o más) | Rail lateral | Lista a la izquierda y detalle a la derecha, sin navegar |

El ancho se mide con `BoxWithConstraints` (`AnchoVentana`), así que cambia al girar la pantalla o en multiventana.

## Estilo

- Material 3 con la paleta del juego: marino, azul, lima y oro, en modo claro y oscuro. `ThemeTest` comprueba el contraste.
- Barlow para el texto y Barlow Condensed para títulos y cifras.
- Tarjetas con borde fino y esquinas de 20 dp, y botones lima para las acciones del juego.

## Permisos

Los dos se piden al usar la función que los necesita, nunca al abrir la app, y con los dos denegados se puede jugar igual.

| Permiso | Cuándo se pide | Si se deniega |
| --- | --- | --- |
| `POST_NOTIFICATIONS` (Android 13+) | Al activar el aviso en el Perfil | El interruptor queda desactivado, con una explicación y "Abrir ajustes" |
| `CAMERA` | Al pulsar "Hacer foto" en el Perfil | Un mensaje lo explica; si Android ya no vuelve a preguntar, ofrece "Abrir ajustes" |

## Estados y accesibilidad

- Todas las pantallas con datos usan `ContenidoSegunEstado`: rueda de carga, error con "Reintentar" o contenido.
- Sin red, una franja de aviso sale arriba en todas las pantallas.
- Los iconos tienen `contentDescription`, o `null` si son decorativos; el gráfico se describe con sus 7 valores.
- Las zonas táctiles miden al menos 48 dp.
