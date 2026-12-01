# Revisión de equivalencia pretest/postest e instrumentos A–D

## Límite documental y A–D descritos previamente

La conversación previa describe A como conversión ordinal del tiempo (1–5), B como conversión ordinal de exactitud (%) a 1–5, C como conversión de cumplimiento (%) a 1–5 y D como calidad de la app medida con ítems Likert de idoneidad, eficiencia y usabilidad. No se encontraron los archivos aprobados/firmados A–D ni el cuestionario con su redacción, versión y constancia de validación. Sí se revisaron `qa/study/INSTRUCCIONES_REGISTRO.md`, `qa/study/registro_pretest_posttest.csv` y `qa/data/observed_quotes_template.csv`. La comparación siguiente es provisional; no modifica instrumentos validados.

## Compatibilidad provisional de A–D con la matriz

| Instrumento descrito | Relación con matriz/datos | Riesgo de equivalencia y cuidado |
|---|---|---|
| A: tiempo recodificado en 1–5 | La matriz de proceso define tiempo en minutos, escala razón. El CSV registra duración en minutos. | La conversión ordinal pierde información y sus intervalos no son uniformes; conservar minutos como dato primario y usar recodificación solo si asesor la mantiene. Aclarar límites exactos para duraciones decimales. Medir mismas marcas de inicio/fin en PRE y POST. |
| B: exactitud porcentual recodificada en 1–5 | La matriz define porcentaje de cotizaciones correctas; el instrumento E1–E6 genera variable binaria por solicitud. | Para equivalencia, conservar por solicitud E1–E6 y quote_correct y calcular porcentaje con mismo denominador. El puntaje 1–5 es una transformación secundaria, no reemplaza proporción cruda; validar intervalos/bordes. |
| C: cumplimiento porcentual recodificado en 1–5 | La matriz define proporción de solicitudes con precio comunicado durante la atención. | Guardar 0/1 por solicitud desde observación independiente y usar el mismo denominador elegible en ambas fases. El checkbox Room no es verificación independiente. El recodificado 1–5 pierde precisión. |
| D: calidad de app mediante Likert | La matriz previamente pegada menciona usabilidad Likert; la solicitud actual propone observar tareas y conservar el cuestionario anterior para revisión. | No combinar ni reemplazar. La calidad de la app solo puede medirse cuando se usa la app; no es naturalmente un indicador PRE/POST del proceso. Mantener el cuestionario como instrumento separado si el asesor confirma, y evaluar aparte la nueva ficha observacional. |

Además, se solicita como referencia ISO/IEC 25010:2023, mientras D/otros documentos usan ISO/IEC 9126 o nombres anteriores. Confirmar norma, edición y etiqueta de dimensión antes de consolidar.

| Dimensión | PRETEST disponible | POSTEST/app | Diferencia que resolver |
|---|---|---|---|
| Tiempo | Formato indica inicio cuando cliente formula solicitud y fin al comunicar precio final | Room inicia al tocar “Nueva cotización”; fin cuando operador confirma comunicación | Inicio no necesariamente coincide. Aplicar observación con mismo inicio/fin en ambas fases; aprobar si se incorpora un campo de inicio real sin cambiar definición. |
| Exactitud | Registrar E1–E6, `error_count` y `quote_correct` con formato existente | Evaluador independiente debe aplicar exactamente E1–E6 también al postest; el panel no agrega esa auditoría | Aprobar elegibilidad, responsable, faltantes y criterio de correcto. |
| Oportunidad | Observar precio comunicado en la misma atención | Room tiene checkbox declarativo; panel divide confirmaciones por capturas completas | Observar postest con misma ficha; aprobar mismo denominador elegible. No confundir declaración con observación. |
| Servicio/modalidad | Registrar códigos y criterios comunes | Room guarda servicio; modalidad de atención no está en `CotizacionEntity` | No inferir modalidad a partir de conexión online/offline. |
| Fase/versionado | PRETEST según protocolo externo | POSTTEST con build y versión | App no asigna fase. Mantener fase del protocolo externo. |

El archivo de instrucciones dice no convertir datos no observados en cero. También define `quote_correct=1` cuando E1–E6 suman cero; conservarlo solo si coincide con el instrumento aprobado.

## Pendiente de revisión documental

Solicitar las copias aprobadas de instrumentos A–D y el cuestionario previo, identificados por versión/fecha y constancia de validación. Comparar textos, escalas/códigos, denominadores y reglas de faltantes. Las letras A–D no están definidas por los archivos actualmente disponibles.

Antes de recolectar datos: aprobar inicio/fin, modalidad, criterios de inclusión/exclusión, denominador de exactitud/oportunidad, tratamiento de faltantes, fase y diseño (muestras pareadas o independientes). Confirmar además edición ISO 25010 y el nombre de dimensión usabilidad/capacidad de interacción.
