# Informe de evidencias del Anexo 07

## Corte y fuentes

Código base revisado: `9c11c06` en `codex/firebase-integration`; rama documental solicitada: `docs/anexo-07-ia`. Fecha del corte: 28-11-2026 (Bogotá). Se contrastaron código fuente, archivos QA, informes previos, historial de commits, ejecuciones guardadas en documentación y la sesión local Codex. No se descargaron datos de clientes ni secretos.

## Evidencia verificable y límites

| Afirmación | Fuente | Lo que sí prueba | Lo que no prueba |
|---|---|---|---|
| App Android instalada/abierta, versión 1.5.1 (9) | [Captura real](https://github.com/Pool-NS/CotizadorLeguaIA/blob/2c427c1/docs/tesis/evidencias/android-home-1.5.1.png); [registro de límites](https://github.com/Pool-NS/CotizadorLeguaIA/blob/2c427c1/docs/tesis/05_limitaciones_y_capturas.md) | Pantalla principal y versión observadas en un teléfono durante sesión | Login, cotización nueva, crash-free a largo plazo o lectura cloud |
| Escritura de una cotización desde Android | [Matriz de pruebas](https://github.com/Pool-NS/CotizadorLeguaIA/blob/2c427c1/docs/tesis/04_matriz_pruebas_evidencia.md); [configuración Firebase](https://github.com/Pool-NS/CotizadorLeguaIA/blob/2c427c1/docs/firebase/CONFIGURACION_Y_DESPLIEGUE.md) | Documento individual observado en Firestore con versión 1.5.0 | Escritura de cada release, medición de negocio o representatividad |
| Reglas de acceso | `firebase-tests/rules.test.js` y log/documentación Firebase | Cinco escenarios del Emulator Suite | Seguridad de todas las capas o penetración externa |
| Tests y build Android | [Matriz de pruebas original](https://github.com/Pool-NS/CotizadorLeguaIA/blob/2c427c1/docs/tesis/04_matriz_pruebas_evidencia.md) | Unit tests, lint y assembleDebug fueron reportados como aprobados localmente el 26-11-2026 | Los test instrumentados no corrieron; no se reejecutaron al crear este anexo |
| Prompt histórico | Transcripciones reproducidas en `trazabilidad-prompts.md`; historial local de Codex | Texto solicitado y fecha cuando se verificó | Modelo exacto, respuesta íntegra de la IA para todo el trabajo ni autoría de línea |
| Autoría y fecha de cambios | `git log` | Identidad/fecha/subject que registra Git | Si el contenido lo redactó la persona, Codex u otra herramienta |

## Evidencia que falta para sustentar el capítulo IV

1. Prueba de cotización y lectura/escritura cloud con 1.5.1 (9), con una captura sin información personal.
2. Registro medido de `durationMillis` de la versión y protocolo usados.
3. CPU, memoria y red medidos directamente en Android Studio Profiler/Perfetto, con condiciones reproducibles.
4. Umbrales no funcionales aprobados por docente y criterio de cumplimiento; todavía no se calcula tasa de cumplimiento.
5. Instrumentos y observaciones de exactitud y oportunidad, más datos reales de pre/post. Las simulaciones para practicar SmartPLS no son evidencia de rendimiento.
6. Evidencia de publicación App Distribution para 1.5.1 (9); el release anterior 1.5.0 sí tiene identificador.
7. Prueba instrumentada de Room/migraciones y UI; análisis independiente de seguridad.

## Integridad de los resultados

Los estados “aprobado” de CI se refieren a la revisión/código que identifica el run, no al resultado estadístico de la tesis. Las trazas de Firebase Performance son métricas agregadas de operaciones compatibles con el SDK y no deben usarse como sustituto de consumo de CPU/RAM o bytes de red medidos en el dispositivo. La captura local de Android se conserva en la carpeta evidencias; no se agregan resultados sintéticos en este anexo.
