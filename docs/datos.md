# Datos

AN-05 · Modelo de Cloud Firestore y fórmulas del juego, revisadas con la hoja [`equilibrado.xlsx`](equilibrado.xlsx) (TT-04).

## Modelo de Firestore

```
users/{uid}
├── zonas/{zonaId}             pistas, cafeteria, tienda, academia, recepcion
└── historial/{yyyy-MM-dd}     un documento por día con recogidas

ranking/{uid}                  la fila de cada club en el ranking global
```

| Documento | Campo | Tipo | Notas |
| --- | --- | --- | --- |
| `users/{uid}` | `nombreClub` | String | Hasta 30 caracteres |
| | `dinero` | Long | Monedas enteras; empieza en 100 |
| | `ultimaRecogida` | Timestamp | Hora del servidor (D6): de aquí sale lo que hay en la caja |
| | `notificacionesActivas` | Boolean | Aviso de caja llena |
| | `escudo` | Blob | Opcional. Foto del escudo: JPEG de 256 × 256 px (HU-22) |
| `zonas/{zonaId}` | `nivel` | Long | Empieza en 1 |
| `historial/{fecha}` | `total` | Long | Monedas recogidas ese día |
| | `porZona` | Map<String, Long> | Lo mismo, repartido por zona |
| `ranking/{uid}` | `nombreClub` | String | Copia del nombre del club (HU-23) |
| | `totalGanado` | Long | Todo lo cobrado, sin restar lo gastado |

- **Solo se guarda lo que cambia.** Los ingresos, los costes y el tope se calculan con `ReglasJuego` a partir del nivel, así que la misma cifra nunca está en dos sitios.
- **La caja no se guarda:** es el tiempo desde `ultimaRecogida` por los ingresos. Por eso gana dinero con la app cerrada sin tener nada en marcha.
- **El escudo va dentro del documento** y no en Firebase Storage, que exige el plan de pago. Ocupa unos 10 o 20 KB y el máximo de un documento es 1 MiB. A cambio, se descarga con cada lectura del club.
- **El ranking va en su propia colección** porque las reglas dan permiso a documentos enteros, no a campos: si los demás leyeran `users/{uid}`, verían también el dinero y el escudo. El precio es repetir el nombre del club.
- **`totalGanado` no es el saldo:** así mejorar no hace bajar puestos. Empieza a contar con la primera recogida tras publicar el ranking; lo cobrado antes no se suma.
- El id de cada día es su fecha: dos recogidas del mismo día suman en el mismo documento, y ordenado como texto queda ordenado por fecha.
- Los nombres de campos y colecciones están una sola vez en `EsquemaFirestore`.

## Operaciones

| Operación | Cómo se escribe |
| --- | --- |
| Crear el club | `WriteBatch`: el usuario y sus 5 zonas, todo o nada |
| Recoger | Transacción: suma la caja a `dinero`, pone `ultimaRecogida` y suma al historial y al ranking |
| Mejorar | Transacción: comprueba el saldo con el dinero del servidor, cobra la caja, descuenta el coste, sube el nivel y suma lo cobrado al historial y al ranking |
| Notificaciones y escudo | `update` de un campo; quitar el escudo borra el campo con `FieldValue.delete()` |

Recoger y mejorar son transacciones para no cobrar dos veces ni gastar dinero que no hay: si otro móvil cambia el club entretanto, Firestore repite la operación con los datos nuevos. El historial y el ranking se suman con `FieldValue.increment` y `SetOptions.merge()`.

## Reglas de seguridad

Todo está denegado salvo lo que permite [`firestore.rules`](../firestore.rules):

- `users/{uid}` y lo que cuelga de él: solo lo lee y lo escribe su dueño.
- `ranking/{uid}`: lo lee cualquiera con sesión. Cada uno escribe solo su fila, con exactamente esos dos campos y sus tipos (`totalGanado` entero y no negativo), y nadie puede borrarla.

Punto débil: las reglas no comprueban que lo cobrado sea verdad, así que un cliente modificado podría ponerse un total falso. Evitarlo exige calcular en el servidor (Cloud Functions).

## Fórmulas (`ReglasJuego`)

| Zona | Ingresos base (monedas/s) | Coste base |
| --- | --- | --- |
| Pistas | 5 | 200 |
| Cafetería | 2 | 80 |
| Tienda | 1 | 50 |
| Academia | 3 | 150 |
| Recepción | 0 (amplía la caja) | 100 |

| Qué | Fórmula |
| --- | --- |
| Ingresos de una zona | `ingresosBase · nivel` |
| Coste de subir de `nivel` a `nivel + 1` | `⌊costeBase · 1,15^nivel + 0,000001⌋` |
| Tope de la caja en segundos | `7200 · nivelRecepcion` |
| Caja pendiente | `min(segundos desde la última recogida, tope) · Σ ingresos` |

El margen de 0,000001 compensa que 1,15 no es exacto en `Double`: sin él, 200 · 1,15 daría 229 en lugar de 230.

## Qué dice la hoja de equilibrado

La hoja tiene los parámetros, el coste y la amortización de cada zona del nivel 1 al 10, y una semana simulada con 3 visitas al día y una mejora por visita. Con los números actuales:

- **Las mejoras son muy baratas para lo que gana el club.** Del nivel 1 al 10, cualquier mejora se amortiza en menos de 4 minutos.
- Un club nuevo gana 39.600 monedas en una hora, y su mejora más cara cuesta 230.
- Al acabar la semana simulada se han recogido unos 16,6 millones de monedas y se han gastado 3.737: lo que limita el progreso son las visitas, no el dinero.

Los valores **no se han cambiado**. Ajustarlos es una decisión del equipo; se probaría primero en la hoja y después en `ReglasJuego` y sus tests.
