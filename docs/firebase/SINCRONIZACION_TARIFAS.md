# Sincronización segura de tarifas

## Alcance

Room sigue siendo la fuente de consulta para cotizar. Las fórmulas y la clave de precio `DimensionPriceKey` no cambian. Firestore contiene una copia compartida de las tarifas vigentes de la organización; la aplicación importa tarifas remotas que no existen localmente y conserva la base local para trabajar sin conexión.

Ruta de documentos:

```text
organizations/{organizationId}/tariffs/{tariffId}
```

`tariffId` es un SHA-256 determinista de `serviceId + salto de línea + concepto`. El mismo servicio y concepto generan siempre el mismo documento, evitando documentos duplicados aunque se repita la sincronización.

Campos del documento: `tariffId`, `serviceId`, `concept`, `unitPrice`, `unit`, `active`, `revision`, `baseRevision`, `editedByUid`, `updatedByUid`, `clientUpdatedAtMillis`, `updatedAt` y `schemaVersion`. `updatedAt` usa hora del servidor de Firestore; `updatedByUid` identifica la cuenta autenticada que publica el cambio. `editedByUid` conserva la cuenta editora si estaba autenticada al guardar localmente; queda nulo si el cambio se hizo sin sesión. Las reglas solo aceptan un `editedByUid` que sea miembro activo de esa organización. No se envían nombres de clientes, texto del requerimiento ni claves.

## Preservación y conflictos

- La migración Room **11→12** agrega únicamente `tariff_sync_outbox` y `cloud_tariff_state`. Cada intención local tiene un ID de operación para que una respuesta de sincronización tardía no cambie el estado de una edición más reciente. No borra ni reescribe `parametro_precio` ni otras tablas.
- El guardado de una tarifa continúa actualizando Room dentro de la transacción existente y guarda una intención de sincronización en la nueva bandeja local. Sin red, los cálculos siguen consultando Room.
- En la primera sincronización, las tarifas locales sin documento remoto se crean con escritura transaccional create-only. Si el documento ya existe, no se reemplaza como parte de la carga inicial.
- Las tarifas remotas sin una tarifa local equivalente se agregan a Room. Si hay un precio local distinto, varios registros locales activos para la misma clave, o el documento remoto cambió desde la última lectura, se conserva el estado local y se marca conflicto.
- Las actualizaciones usan `baseRevision` compare-and-set. Una revisión remota distinta o una tarifa eliminada detiene la escritura y deja un conflicto para revisión humana; no se aplica “última escritura gana”.
- No se permite borrar documentos de tarifas desde la app ni mediante las reglas propuestas. El historial local de precios anteriores no se elimina.
- Tras revisar el conflicto y decidir el precio correcto, un administrador autorizado puede volver a guardar expresamente la tarifa aprobada; eso crea una nueva revisión basada en la versión remota observada.

## Permisos requeridos

El miembro debe tener `active: true` para leer. Para crear o actualizar tarifas debe ser `active: true` y tener `role: "admin"` o `role: "owner"` en `organizations/{organizationId}/members/{uid}`. Los operadores pueden leer, pero no publicar. La app conserva su autenticación por correo y contraseña existente; no hay registro público.

Las reglas actualizadas están en `firestore.rules`; las pruebas del emulador están en `firebase-tests/rules.test.js`. **Las reglas aquí son cambios de código, no reglas desplegadas.** No se ejecutó ningún despliegue. Antes de una prueba real, el administrador debe revisar y publicar las reglas, y asignar el rol a la cuenta de prueba en Firebase Console. Sin ese paso, el servicio rechazará escrituras, lo cual es el comportamiento seguro.

## Prueba manual en Android y Firebase Console

1. En Firebase Console, abre **Firestore Database → Datos → organizations → `{organizationId}` → tariffs**. Si la colección aún no existe, aparecerá después de la primera sincronización autorizada.
2. En `members → {uid}`, verifica `active: true` y `role: admin` (o `owner`) para la cuenta que probará escrituras.
3. En Android, abre **Panel del jefe → Tarifas → Sincronizar tarifas** e inicia sesión con esa cuenta si hace falta.
4. Comprueba el resumen en pantalla: nuevas descargadas, enviadas, conflictos y pendientes.
5. Vuelve a Firebase Console y confirma un documento con `serviceId`, `concept`, `unitPrice`, `updatedAt` y `updatedByUid`. Repite la sincronización: el número de documentos no debe aumentar para la misma clave.
6. Desactiva temporalmente la red del teléfono y crea una cotización. Debe seguir calculándose desde Room; la prueba sin red no debe crear ni actualizar documentos remotos.
7. Para probar conflicto sin alterar una tarifa comercial, usa solo el emulador de Firestore: cambia la revisión/precio entre la lectura y la escritura y verifica que las reglas bloqueen la baseRevision obsoleta y que la app marque el conflicto sin cambiar el precio local.

## Límites de evidencia

Los tests de reglas y unitarios no demuestran por sí solos una operación en el proyecto Firebase real. Para evidencia de sustentación, registra fecha, versión instalada, usuario de prueba no personal, documento observado en Console y resultado en el teléfono. No presentes el emulador como escritura de producción.
