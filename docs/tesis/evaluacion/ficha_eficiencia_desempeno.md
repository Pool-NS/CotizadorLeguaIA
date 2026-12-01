# Ficha de eficiencia de desempeño

Propuesta instrumental pendiente de aprobación. No llenar con umbrales ni resultados de ejemplo. Usar como formato de datos `qa/data/technical_efficiency_runs_template.csv`; esta ficha no altera esa plantilla.

## Identificación por ejecución

Registrar run_id, escenario/caso, fecha UTC, versión, commit, variante/build, modelo y API Android, batería y condición térmica disponible, red/condición, herramienta y versión, operación, repetición, métrica/unidad, errores, interrupciones y referencia al archivo crudo.

| Medición | Método | Campos | Evidencia |
|---|---|---|---|
| Tiempo de respuesta | Repetir escenario fijo con Android Profiler/Perfetto; trazas existentes `quote_calculation`, `cloud_quote_query`, `cloud_quote_sync`, `ai_interpretation` pueden complementar | Duración individual en ms, operación, resultado/error | Traza/exportación, captura y condiciones |
| CPU | Perfetto/CPU Profiler durante ventana y escenario definidos | Valor y unidad reportados, proceso, periodo | Archivo crudo y captura identificable |
| Memoria | Android Studio Profiler/Perfetto | Especificar RSS, heap u otra medida; conservar serie y pico | Archivo crudo y captura |
| Red | Network Profiler o instrumento Android compatible, acotado a una operación | Bytes TX y RX en filas separadas; condición de red/caché | Exportación/captura y operación |

## Reglas

1. Acordar con el asesor escenario, dispositivo, repeticiones, estadístico, exclusiones y umbrales antes de evaluar cumplimiento.
2. Conservar fallos/timeouts; no eliminar atípicos sin criterio previo.
3. No llamar RAM al heap ni reportar porcentaje CPU sin especificar el método de la herramienta.
4. Firebase Performance es agregado/muestreado y no sustituye CPU/RAM ni el tiempo comercial.
5. Si no hay mediciones válidas, dashboard: “Sin mediciones registradas”; nunca rellenar cero.

Estado observado en la documentación: hay trazas para ciertas operaciones y una plantilla técnica, pero no valores reales de CPU, RAM y TX/RX registrados.
