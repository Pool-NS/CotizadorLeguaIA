# Inventario, tarifas y Firebase

## Estado de esta entrega

- Room/SQLite continúa siendo la copia local y permite consultar y cambiar el inventario sin Internet.
- El inventario se sincroniza manualmente con `organizations/{organizationId}/materials`, `stock` y `stockMovements`.
- Las tarifas vigentes continúan en Room; su sincronización existente usa `organizations/{organizationId}/tariffs`.
- Las operaciones de escritura en la nube requieren sesión Firebase y membresía activa con rol `owner` o `admin`. Los operadores pueden consultar; sus cambios locales se conservan para que los publique una cuenta autorizada.
- La edición de precios crea una nueva tarifa vigente y conserva la anterior en el historial local. No existe borrado definitivo desde la app.
- El stock se modifica con ingreso/reposición o salida/ajuste con motivo obligatorio. Editar una ficha cambia nombre, categoría o presentación, sin reescribir el saldo. Archivar oculta el material de la lista activa y conserva sus movimientos y cotizaciones; la pantalla permite restaurarlo con el saldo conservado.
- Los cambios de Room no se envían silenciosamente: la pantalla muestra que son locales y requiere tocar **Sincronizar inventario**. Así la app no presenta un guardado local como si ya estuviera en Firebase.
- Las categorías de Carpas aceptan Lino económico, Lino liviano y Lino pesado. Toldos aceptan Tarflex 200 gramos, Tarflex 300 gramos, Lona orillo azul, Lona orillo rojo y PVC. No se asignaron precios nuevos: cada precio debe ser el que apruebe el taller.

## Esquema remoto

```text
organizations/{organizationId}/materials/{materialId}
  materialId, name, category, presentation, unit, active
  revision, baseRevision, updatedByUid, updatedAt, schemaVersion

organizations/{organizationId}/stock/{materialId}
  materialId, quantity, unit, revision, baseRevision
  updatedByUid, updatedAt, schemaVersion

organizations/{organizationId}/stockMovements/{movementId}
  movementId, materialId, type, quantityChange, unit, occurredAtMillis
  reason, actorUid, schemaVersion, uploadedAt

organizations/{organizationId}/tariffs/{tariffId}
  Esquema preexistente gestionado por FirebaseTariffRepository.
```

Los documentos de material y saldo se escriben juntos en una transacción Firestore y comparten revisión. Antes de aplicar una modificación, la app compara la última revisión/fingerprint sincronizada; los cambios simultáneos se reportan como conflictos y la copia local no se reemplaza automáticamente. Los movimientos son append-only: no se actualizan ni eliminan.

## Preparar Firebase antes del uso compartido

1. Confirma que `google-services.json` corresponda a la app `com.leguia.cotizadoria` y que la compilación tenga configurado el ID de organización. En este checkout, el archivo local ignorado `local.properties` ya contiene `firebaseOrganizationId`; no publiques ese archivo.
2. En Firebase Authentication, habilita el proveedor de inicio de sesión que utilizará el personal y crea/invita la cuenta administradora.
3. En Firestore, confirma que exista la base de datos en el proyecto asociado a `google-services.json`.
4. Obtén el UID exacto de la cuenta autorizada desde Authentication. Crea mediante Firebase Console o Admin SDK la membresía:

   ```text
   organizations/{organizationId}/members/{uid}
   { "active": true, "role": "owner" }
   ```

   Usa `role: "admin"` si no será la propietaria. La aplicación cliente no puede crear ni cambiar membresías; eso evita que un usuario se otorgue permisos.
5. Revisa las reglas versionadas en `firestore.rules` y despliega las reglas al proyecto correcto desde la raíz del repositorio:

   ```powershell
   firebase use <project-id>
   firebase deploy --only firestore:rules
   ```

   No despliegues hasta confirmar el proyecto y revisar el diff de reglas; las reglas son compartidas con los datos que ya estén en producción.
6. Inicia sesión en la APK con la cuenta cuyo UID se registró. En **Panel del jefe → Stock**, toca **Sincronizar inventario**. Repite en **Tarifas** para sincronizar precios.
7. En Firebase Console abre **Firestore Database → Datos → organizations → {organizationId}** y verifica `materials`, `stock` y `stockMovements`. La primera sincronización cargará el inventario local que tenga datos completos; futuras sincronizaciones mostrarán actualizaciones.
8. Para editar un precio usa **Panel del jefe → Tarifas → Editar precio**; confirma la nueva versión y luego sincroniza. Para reponer stock usa **Stock → Reponer**. Para consumos o ventas, registra una salida con motivo. Para retirar un material, usa **Archivar**, no una eliminación definitiva.

## Conflictos, respaldo y recuperación

- Room es la copia disponible en el teléfono; no desinstales la app ni borres sus datos antes de sincronizar y verificar la copia en Firestore.
- Si el mensaje muestra conflictos, detén la edición simultánea. Revisa los documentos y el responsable/fecha (`updatedByUid`, `updatedAt`) en Firestore; decide cuál valor debe prevalecer y vuelve a ingresarlo desde el dispositivo administrador. La sincronización no resuelve conflictos sobrescribiendo automáticamente.
- Si una cuenta no tiene permisos, sincronizar puede descargar datos si es miembro activo, pero no subirá cambios. La cuenta `owner`/`admin` debe hacer la sincronización.
- Los movimientos no se borran. El archivado establece `active=false`; la restauración vuelve a `active=true` sin modificar el historial.

## Límites por resolver antes de producción

- La actualización prepara la versión `1.5.2` (código `10`), para que Android la reconozca como actualización de la `1.5.1` anterior.
- Las reglas versionadas se publicaron el 17/12/2026 en el proyecto Firebase `cotizador-leguia-poolns-2026`; la CLI confirmó `Deploy complete`. La publicación solo incluyó `firestore.rules` y no modificó documentos de Firestore.
- La publicación de reglas no demuestra por sí sola una sincronización real desde un teléfono. Falta verificar lectura y escritura de materiales, stock y tarifas con una cuenta miembro autorizada en el dispositivo.
- Debe verificarse que la cuenta del teléfono tenga la membresía de organización correcta. Iniciar sesión por sí solo no otorga permiso de escritura.
- No se creó una APK firmada de producción ni se publicó en App Distribution. `assembleDebug` produce una APK de depuración, no una distribución de producción. Configura una clave de firma de publicación bajo tu custodia antes de distribuir `1.5.2`.
- La URL HTTPS del backend de IA para `release` se toma de `aiBackendUrlRelease` en `local.properties`, que no se sube a Git. El archivo local de este entorno ya define una URL HTTPS, pero esta compilación no verificó su disponibilidad ni la respuesta de Gemini. No se incluye la clave Gemini en Android.
- Debe verificarse el flujo de restauración y los conflictos de catálogo en el dispositivo y en Firestore antes de darlo por validado en producción.

## Verificación de compilación

En Windows, con JDK 21 (Android Studio JBR) configurado:

```powershell
./gradlew.bat assembleDebug
```

Salidas de esta entrega:

- Depuración: `app/build/outputs/apk/debug/app-debug.apk`.
- Publicación optimizada sin firma: `app/build/outputs/apk/release/app-release-unsigned.apk`.

Resultados observados el 17/12/2026:

- `assembleDebug` terminó correctamente con Gradle 8.14.4 y produjo la APK local de depuración. No es una APK de producción.
- La compilación `assembleRelease` no pudo completarse: Windows devolvió `Unable to delete directory` para `app/build/intermediates/dex/release/minifyReleaseWithR8/classes.dex`, porque otro proceso mantiene abierto ese archivo. No se forzó su eliminación. No hay evidencia de una APK release firmada ni de distribución.
- Las 12 pruebas de reglas Firestore pasaron en el emulador local. Las reglas se desplegaron al proyecto real `cotizador-leguia-poolns-2026`; la CLI confirmó el despliegue.
- La compilación de depuración valida compilación Android/Room, pero no reemplaza la prueba real de sincronización con Firestore desde un teléfono.
