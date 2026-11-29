# 07. Pruebas y validación

## Evidencia de ejecución disponible (corte 26-11-2026)

| Verificación | Resultado documentado | Límite |
|---|---|---|
| Android `testDebugUnitTest` | Aprobado localmente | No sustituye pruebas en dispositivo ni experimento de campo. |
| Android `lintDebug` | Aprobado localmente | No equivale a auditoría de seguridad independiente. |
| Android `assembleDebug` | Aprobado; APK 1.5.1 (9) | APK de ensayo, no publicación de tienda. |
| `compileDebugAndroidTestKotlin` | Aprobada compilación del test instrumentado | La instalación fue cancelada por Android; cero pruebas instrumentadas ejecutadas. |
| Reglas Firestore Emulator | Cinco casos aprobados | Pruebas de emulador, no operación real de cliente. |
| Escritura Firestore desde Android | Documento de prueba de versión 1.5.0 visible en Console | Una verificación individual; no muestra lectura desde 1.5.1 ni rendimiento representativo. |
| Backend `unittest` local | No completó dentro del tiempo disponible | No se reporta aprobado. |
| Profiler/Perfetto CPU, RAM y red | No ejecutado | Pendiente. |
| Gemini en vivo | No ejecutado en la auditoría citada | Las pruebas simuladas no prueban disponibilidad externa. |

Las pruebas unitarias específicas se encuentran en `app/src/test/java/com/leguia/cotizadoria/domain/` y `components/`. La prueba de UI del ojo es `app/src/androidTest/java/com/leguia/cotizadoria/components/CampoContrasenaTest.kt`. Backend: `backend/api/tests/test_app.py`. Reglas: `firebase-tests/rules.test.js`.

## Interpretación académica

El resultado verde de CI o de una suite es evidencia de calidad técnica de ese código, no resultado estadístico de mejora del negocio. El CSV sintético de SmartPLS y los casos de prueba diseñados no se tratan como observaciones reales. Tiempo total, exactitud y cumplimiento requieren el protocolo aprobado y registros de atención auténticos, anonimizados y separados por pre/post.

Detalles y archivos de soporte en [informe de evidencias](informe-evidencias.md), [matriz de pruebas del snapshot funcional](https://github.com/Pool-NS/CotizadorLeguaIA/blob/2c427c1/docs/tesis/04_matriz_pruebas_evidencia.md) y [plan de medición](https://github.com/Pool-NS/CotizadorLeguaIA/blob/2c427c1/qa/firebase/plan-medicion-eficiencia.md).
