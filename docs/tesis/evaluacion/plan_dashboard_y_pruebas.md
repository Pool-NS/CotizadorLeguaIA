# Plan de implementación controlada del dashboard

## Apartados propuestos

1. **Calidad del software:** idoneidad funcional; eficiencia técnica (tiempo por operación, CPU, RAM y TX/RX separados); usabilidad/capacidad de interacción con el instrumento aprobado.
2. **Proceso de cotización:** tiempo, exactitud y cumplimiento/oportunidad, filtrados por fase si el protocolo y registros lo permiten.
3. **Actividad comercial:** conservar gráficos de solicitudes por fecha, estado y servicio como contexto, fuera de los resultados de calidad y tesis.

Cada visual debe mostrar unidades, fuente, periodo/fase, `n/N` y faltantes. Con cero filas válidas: “Sin mediciones registradas”, no 0 %. Distinguir observación humana, Room, Firestore, Profiler/Perfetto y pruebas automatizadas.

## Secuencia técnica

1. **Especificar:** confirmar ERS completa, edición normativa, instrumentos A–D/cuestionario anterior, inicio/fin, modalidad, elegibilidad, denominadores, exclusiones y criterios E1–E6. Los IF del checklist siguen provisionales hasta cotejar ERS.
2. **Separar datos:** diseñar registros académicos independientes del flujo comercial; usar IDs seudónimos y no incluir texto/personales. No subir datos académicos a Firestore por defecto. Si hace falta Room, preparar migración aditiva y probar conservación antes de aplicar.
3. **Instrumentar/agregar:** capturar Profiler/Perfetto con procedencia; diferenciar TX/RX, CPU y tipo de memoria; conservar nulos, fallos y datos crudos. Agregadores puros con denominadores explícitos; no cambiar fórmulas de cotización.
4. **Presentar:** agregar secciones Calidad y Proceso, mantener Comercial complementaria. CSVs separados y estado vacío veraz.
5. **Acreditar:** guardar build, versión, commit, dispositivo, protocolo, fuente, archivo crudo y captura saneada.

## Pruebas planificadas

- Unitarias: fórmulas, n/N, filtros, null/vacío, duración inválida, errores/timeouts y ausencia de división por cero.
- Room/migración: inserción/lectura de mediciones y preservación de cotizaciones preexistentes; migración desde versiones que estén instaladas.
- CSV: columnas, privacidad, encoding, celdas vacías, validación e import/export.
- Firebase: confirmar que no cambian reglas ni sincronización comercial; impedir inclusión accidental de datos de estudio/personales.
- UI: navegación de las tres secciones, filtros, etiquetas/unidades/fuente, estado vacío y accesibilidad.
- Idoneidad: ejecutar cada fila de checklist y adjuntar evidencia. Los TC-001…TC-200 actuales están marcados no ejecutados y requieren revisión por duplicidad/generalidad.
- Eficiencia: escenarios repetibles aprobados en teléfono objetivo, Profiler/Perfetto y datos crudos con condiciones completas.
- Interacción: tareas iguales y protocolo aprobado con participantes reales; éxito, segundos, errores y ayudas, sin Likert en esta ficha.
- Proceso: usar criterio idéntico PRE/POST, cotejar denominadores y revisar faltantes antes de estadística.

## Aprobación metodológica frente a mejora técnica

| Aprobación del asesor | Mejora técnica posterior a esa aprobación |
|---|---|
| Edición ISO y nombre de dimensión; ficha de interacción vs cuestionario previo | Etiquetas, unidades y estado vacío de gráficos |
| Equivalencia PRE/POST, evento inicial/final, modalidad, inclusión/exclusión y denominadores | Exportación validada, filtros y trazabilidad de fuente/versionado |
| Definición de E1–E6, auditor, umbrales, repeticiones y estadístico | Agregadores puros, pruebas unitarias/UI, accesibilidad |
| Muestra/diseño de análisis y cualquier cambio de hipótesis | Migración aditiva probada que conserve filas existentes |

Este paquete incorpora formatos documentales vacíos. No modifica fórmulas de cotización, cuestionarios, base de datos o reglas de Firebase; no realiza merge ni despliegue.
