# 08. Implementación y despliegue

## Estado local, nube y distribución

- **Android:** el historial de evidencia reporta instalación y apertura en teléfono físico, versión 1.5.1 (9); la captura está en `docs/tesis/evidencias/android-home-1.5.1.png`. No se afirma que las pruebas de login, nueva cotización o lectura Firestore de esa versión hayan terminado.
- **Firestore:** proyecto y app Android configurados; base `nam5` (EE. UU.); reglas e índices publicados; Authentication Email/Password habilitado; membresía de prueba autorizada. El 25-11-2026 se verificó un documento de cotización creado por Android con versión 1.5.0. Ver [registro detallado de Firebase](https://github.com/Pool-NS/CotizadorLeguaIA/blob/2c427c1/docs/firebase/CONFIGURACION_Y_DESPLIEGUE.md).
- **Distribución:** App Distribution reporta release de ensayo 1.5.0 `48gqqn14hcu58`. El intento de publicar 1.5.1 no devolvió identificador verificable y queda pendiente.
- **CI:** `.github/workflows/quality-security.yml` contiene pruebas Android/backend y análisis CodeQL. El reporte CodeQL se conserva como artefacto SARIF porque Code Scanning no está habilitado en el plan del repositorio. `.github/workflows/firebase-distribution.yml` requiere secretos en GitHub Actions y es manual.
- **Backend:** el APK usa un endpoint FastAPI configurable; la URL no se declara activa en producción por no existir en este anexo una comprobación verificable de disponibilidad continua.

## Reproducibilidad y privacidad

Los valores locales de Firebase y el archivo `google-services.json` se excluyen del repositorio. No se incluyen credenciales de la cuenta de prueba, tokens, claves API ni datos personales. La APK debug es para pruebas. Antes de recolectar datos reales, revisar aviso/consentimiento, minimización y permisos de acceso; el UID Firebase es seudónimo, no dato anónimo.

## Pendientes de despliegue

Verificar en teléfono una lectura y escritura de cotización de 1.5.1, duración válida y versión del registro cloud; confirmar release 1.5.1 con respuesta del servicio; configurar secretos CI sin versionarlos; validar endpoint HTTPS y protección del backend; capturar evidencia de consola sin exponer cuentas ni información sensible.
