---
paths:
  - "app/src/main/java/**/data/**/*.kt"
  - "app/src/main/java/**/di/**/*.kt"
  - "app/src/main/java/**/notifications/**/*.kt"
  - "firestore.rules"
---

# Reglas de la capa de datos (Firebase, Hilt y WorkManager)

## Repositorios

- Interfaz en `data/repository/` (`ClubRepository`) e implementación con Firebase al lado (`FirestoreClubRepository @Inject constructor(...)`). Se enlazan en `di/RepositoryModule` con `@Binds` y `@Singleton`.
- Solo los repositorios importan `com.google.firebase.*`. Los modelos de `data/model/` son clases de Kotlin sin anotaciones de Firebase.
- Para observar datos, `Flow` a partir de los *listeners* de Firestore (`snapshots()` o `callbackFlow` con `awaitClose { registro.remove() }`).
- Para operaciones, `suspend fun ...: Result<T>` con `await()` y `runCatching` o `try/catch`. Ninguna excepción de Firebase sale del repositorio.
- No uses `!!`: un documento que falta es un error que se devuelve, no una caída.

## Firestore

- Rutas fijas: `users/{uid}`, `users/{uid}/zonas/{zonaId}`, `users/{uid}/historial/{yyyy-MM-dd}`. Los nombres de campos y colecciones van en constantes, no repetidos como texto.
- Recoger y mejorar se hacen con `runTransaction`: se lee, se calcula con `ReglasJuego` y se escribe dentro de la misma transacción. Nunca dos escrituras sueltas.
- `ultimaRecogida` se escribe con `FieldValue.serverTimestamp()` (D6). El historial se suma con `FieldValue.increment()`.
- El `uid` siempre sale de `FirebaseAuth.currentUser`; si no hay sesión, se devuelve un error.
- Cualquier cambio en el modelo se refleja en `docs/datos.md` y, si afecta a permisos, en `firestore.rules`.

## Reglas de seguridad (`firestore.rules`)

- Por defecto todo está denegado. Cada usuario solo puede leer y escribir `users/{uid}/**` si `request.auth.uid == uid`.
- No abras reglas "para probar": usa el emulador de Firebase o una cuenta de prueba.

## Hilt

- `di/FirebaseModule` provee `FirebaseAuth` y `FirebaseFirestore` como `@Singleton` con `@Provides`.
- Nada de `FirebaseFirestore.getInstance()` fuera de ese módulo.

## Notificaciones

- `CajaLlenaWorker` (`@HiltWorker` si necesita dependencias) solo muestra el aviso; no lee Firestore.
- Se programa con `enqueueUniqueWork(..., ExistingWorkPolicy.REPLACE, ...)` para que solo haya un aviso pendiente.
