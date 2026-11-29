# 09. Mantenimiento y mejora continua

## Mecanismos observados

El historial muestra commits de corrección y mantenimiento, Dependabot y un flujo GitHub Actions para tests, lint, build, auditoría de dependencias y CodeQL. La separación por commits facilita revisar cambios, aunque no hay evidencia suficiente para afirmar aprobación formal por pares para cada cambio.

La documentación y plantillas viven junto con el código (`docs/`, `qa/`). Un registro operativo se considera dato de investigación solo después de aplicar el protocolo de recolección; telemetría técnica agregada de Firebase debe analizarse separadamente.

## Ciclo propuesto compatible con evidencia

1. Registrar incidencia o solicitud con ID y evidencia no sensible.
2. Determinar si afecta reglas comerciales, privacidad, seguridad o metodología; solicitar aprobación cuando cambie una regla o instrumento.
3. Cambiar en rama de trabajo y revisar diff.
4. Ejecutar las pruebas pertinentes y guardar los resultados reales.
5. Actualizar trazabilidad, documentación y versión.
6. Revisar métricas posteriores y conservar las limitaciones.

Este ciclo es una recomendación para los cambios futuros, no prueba de que todos los cambios históricos hayan seguido un proceso formal. Mantener las reglas Firestore con mínimo privilegio, rotar secretos si se exponen y monitorear dependencias/servicios.

## Mejoras pendientes prioritarias

Verificación UI instrumentada en un dispositivo; prueba de migraciones Room; lectura desde Firestore con 1.5.1; medición física de CPU/RAM/red; exactitud y oportunidad mediante instrumentos aprobados; aprobación de umbrales; confirmación de distribución 1.5.1; controles server-side de autenticación y tasa en FastAPI.
