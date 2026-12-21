package es.ucam.clubpadel.ui.theme

import androidx.compose.ui.graphics.Color

// Paleta base del juego, sacada de la guía de estilo del plan.
val Marino = Color(0xFF0F2A44)
val Azul = Color(0xFF1E5FA8)
val AzulPista = Color(0xFF2D6CB5)
val Lima = Color(0xFFC8E04A)
val Oro = Color(0xFFF2B134)
val Crema = Color(0xFFF1EEE3)
val Hierba = Color(0xFFD6E8C8)

// Colores de los bocetos (docs/bocetos): fondo de pantalla, texto secundario y bordes de las tarjetas.
val FondoBoceto = Color(0xFFF3F6F9)
val GrisTexto = Color(0xFF5B6B7B)
val BordeTarjeta = Color(0xFFDCE4EC)
val OroBorde = Color(0xFFB9780B)
val AzulHielo = Color(0xFFE6EEF8)
val AzulBarraSuave = Color(0xFFBFD3EA)
val TextoNocheSuave = Color(0xFF9FB6D0)
val TextoCabeceraSuave = Color(0xFFC9D8EA)

// Escena del club (HU-15): suelos de las zonas, solares, árboles y bordes, sacados del SVG del boceto.
val SueloGris = Color(0xFFE3EAF1)
val SueloCafeteria = Color(0xFFFFF4DA)
val SolarRelleno = Color(0xFFEEF3F8)
val SolarBorde = Color(0xFF8FA6BD)
val ArbolRelleno = Color(0xFF9CC58A)
val ArbolBorde = Color(0xFF5E8F4B)
val ArbolBrillo = Color(0xFFB7D8A5)
val BordeVistaPrevia = Color(0xFFBCD3AA)
val AsaPanel = Color(0xFFC5D1DD)

// Efectos de juego (bloque 6): flecha de "esta zona ya se puede pagar".
val VerdeMejora = Color(0xFF2E9D4E)

// Roles de Material 3 derivados de la paleta (TT-10).
// Regla: un color "on" (texto o icono) siempre contrasta con el color sobre el que va.
// Lima y Oro son claros, así que en modo claro se usan como contenedores con texto oscuro
// y la versión oscura de cada uno hace de color principal.

// --- Modo claro ---
val AzulClaroContenedor = Color(0xFFD4E3FF)
val AzulNoche = Color(0xFF001C3A)
val LimaOscuro = Color(0xFF526100)
val LimaNoche = Color(0xFF181E00)
val OroOscuro = Color(0xFF7A5900)
val OroNoche = Color(0xFF261A00)
val BordeClaro = Color(0xFF75796C)
val SuperficieBlanca = Color(0xFFFFFFFF)
val SuperficieClaraBaja = Color(0xFFF7F4EB)
val SuperficieClaraAlta = Color(0xFFEAE7DC)
val SuperficieClaraMaxima = Color(0xFFE4E1D6)

// --- Modo oscuro ---
val AzulSuave = Color(0xFFA6C8FF)
val AzulProfundo = Color(0xFF00315F)
val LimaProfundo = Color(0xFF2A3300)
val LimaContenedorOscuro = Color(0xFF3E4A00)
val LimaBrillante = Color(0xFFE2FA63)
val OroProfundo = Color(0xFF402D00)
val OroContenedorOscuro = Color(0xFF5C4300)
val OroSuave = Color(0xFFFFDEA6)
val TextoSecundarioOscuro = Color(0xFFC1C7CF)
val BordeOscuro = Color(0xFF8B929A)
val BordeSuaveOscuro = Color(0xFF3A5674)
val SuperficieOscuraMinima = Color(0xFF09192A)
val SuperficieOscuraBaja = Color(0xFF13314F)
val SuperficieOscura = Color(0xFF173757)
val SuperficieOscuraAlta = Color(0xFF1E4062)
val SuperficieOscuraMaxima = Color(0xFF26496E)

// Error: los valores estándar de Material 3, que ya cumplen el contraste.
val RojoError = Color(0xFFBA1A1A)
val RojoErrorContenedor = Color(0xFFFFDAD6)
val RojoErrorNoche = Color(0xFF410002)
val RojoErrorSuave = Color(0xFFFFB4AB)
val RojoErrorProfundo = Color(0xFF690005)
val RojoErrorContenedorOscuro = Color(0xFF93000A)
