# 01. Comprensión del negocio

## Objetivo

Apoyar al personal del negocio Leguía en la recepción de un requerimiento, identificación del servicio y sus medidas, consulta de parámetros de tarifa, preparación de una cotización referencial y comunicación de su estado. La decisión comercial final corresponde a una persona.

## Necesidad y alcance comprobados

El repositorio implementa una app Android con captura manual y asistencia opcional de interpretación generativa. El proyecto mide como resultados de investigación el tiempo, la exactitud y el cumplimiento/oportunidad; su definición operacional se remite a la matriz e instrumentos aprobados por el docente, que no están completos dentro del código. La app no determina por sí sola la exactitud real ni prueba que el precio se comunicó efectivamente.

El manejo de inventario permite registrar saldo y movimientos. No se encontró una regla de consumo por producto que permita descontar material automáticamente a partir de una cotización. Por esa razón, el saldo visible no equivale a factibilidad de producción.

## Actividades y evidencia

- Requerimientos de interfaz, cotización, IA, tarifas, stock y medición aparecen en prompts recuperados; ver IDs `P-UI-01`, `P-AUD-01` y `P-FB-01` en [trazabilidad-prompts.md](trazabilidad-prompts.md).
- Los módulos funcionales están en `screens/`, `domain/`, `data/` y `viewmodel/` bajo `app/src/main/java/com/leguia/cotizadoria/`.
- La interpretación de requerimientos usa un backend separado; no sustituye la revisión humana ni el motor local de tarifas.
- Firebase almacena cotizaciones minimizadas de una organización para sesiones autorizadas; Room continúa siendo el almacenamiento local.

## Resultado y pendientes

La necesidad se tradujo en captura, consulta de tarifas, persistencia local, sincronización cloud opcional y trazas de operación. Quedan por aprobar con el docente las definiciones exactas de población, unidad de análisis, modalidad, exactitud y cumplimiento; también falta recolectar mediciones pretest/posttest reales. No se deduce impacto de negocio a partir de tests del software.
