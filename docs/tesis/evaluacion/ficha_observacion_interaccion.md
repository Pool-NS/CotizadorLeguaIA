# Ficha de observación de interacción mediante tareas

**Propuesta nueva, no validada.** No incluye Likert y no sustituye el cuestionario anterior.

## Datos de sesión

Código anónimo de participante/observador, fecha, dispositivo/API, versión/commit, condición de red, ambiente, familiarización definida por protocolo, consentimiento/autorización aplicable y referencia a evidencia saneada. No iniciar observación con personas antes de aprobar el protocolo.

## Tareas candidatas

| ID | Instrucción neutral | Criterio observable propuesto |
|---|---|---|
| UX-01 | Inicia una cotización del servicio indicado y completa la solicitud | Llega al resumen o identifica la información faltante indicada por la app |
| UX-02 | Usa IA si está disponible y revisa la propuesta antes de continuar | Revisa/corrige o continúa manualmente si IA no está disponible |
| UX-03 | Busca la tarifa aplicable al caso de práctica | Encuentra la tarifa o reconoce que no hay una aplicable |
| UX-04 | Registra un movimiento de stock de ensayo | Completa la operación y reconoce la confirmación/saldo presentado |
| UX-05 | Filtra el panel al periodo indicado y exporta el archivo | Aplica filtro e inicia/termina exportación |

El asesor debe aprobar las tareas y criterios. Si una función no existe en el build, marcar `NO_EJECUTABLE` con causa; no contarlo automáticamente como éxito o fallo del participante.

## Procedimiento/registro

Una fila en `registro_tareas_interaccion.csv` por participante y tarea. Iniciar cronómetro al leer la instrucción y detenerlo al cumplir el criterio; anotar pausas externas. Registrar resultado `EXITOSA`, `PARCIAL`, `NO_EXITOSA` o `NO_EJECUTABLE`, segundos, errores observables/códigos, recuperaciones, ayudas solicitadas y evidencia sin datos personales. Anotar hechos, no opiniones.

Tras validación, resumir por tarea éxito con n/N, distribución del tiempo, errores y ayudas. No crear puntuación global ni umbrales sin aprobación metodológica.
