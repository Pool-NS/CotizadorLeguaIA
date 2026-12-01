# Guía para registrar y leer indicadores en la APK

El acceso aparece en **Panel del jefe → Evaluación de tesis**. Las fichas de esta pantalla guardan observaciones de evaluación en Room, separadas de las cotizaciones y tarifas comerciales. La migración 12→13 agrega tablas; no modifica ni borra registros comerciales.

## Calidad del software

| Indicador | Qué registrar en la APK | Evidencia requerida | Cuándo aparece un resultado |
|---|---|---|---|
| Idoneidad funcional | ID de requisito, ID de caso, resultado PASS/FAIL/BLOCKED y referencia de evidencia | Caso ejecutado y captura, reporte o artefacto consultable | El porcentaje incluye requisitos con ejecuciones PASS/FAIL documentadas; cada caso de ese requisito debe tener resultado evaluable. Los requisitos sin prueba no entran en el denominador. No equivale al cumplimiento de toda la ERS. |
| Eficiencia de desempeño | Una medición por métrica y operación; nombre, valor, unidad, herramienta, escenario, fecha, versión y referencia de evidencia. Registrar CPU, memoria, TX/RX y duración por separado. | Archivo o captura de Android Studio Profiler, Perfetto u otra herramienta consignada | Se muestra n y promedio por tipo/unidad, además de las últimas ocho observaciones. El panel no estima métricas faltantes ni calcula cumplimiento contra umbrales no aprobados. |
| Usabilidad / interacción | ID de tarea, desenlace (exitosa/parcial/no exitosa), duración, errores, ayudas y evidencia | Observación de una tarea real y referencia al registro | Los conteos son preliminares. La APK marca el instrumento `PENDING_APPROVAL`; no calcula un porcentaje de éxito validado. La aprobación metodológica y su referencia no se gestionan desde esta pantalla. |

## Proceso de cotización

Crear una observación por solicitud atendida. Elegir PRETEST o POSTTEST y registrar:

1. **Inicio:** hora en que el cliente formula la solicitud. **Fin:** hora en que se le comunica el precio final. No usar el tiempo de cálculo interno como sustituto.
2. Indicar si la observación es elegible conforme al protocolo aprobado. Los registros no elegibles quedan fuera de las métricas.
3. Registrar cada error E1–E6 como Sí, No o No observado según la ficha vigente. Para calcular exactitud, los seis deben estar observados; “No observado” no se interpreta como ausencia de error.
4. Indicar si se comunicó el precio durante la misma atención. El denominador incluye solo observaciones elegibles donde ese dato fue observado.
5. Usar código anónimo de solicitud/observador y referencia de evidencia sin nombres, teléfonos ni texto del cliente.

El panel presenta mediana de duración en minutos; exactitud = cotizaciones elegibles sin ninguno de E1–E6 / cotizaciones elegibles con E1–E6 completos; oportunidad = precios comunicados en la misma atención / observaciones elegibles con comunicación observada. PRETEST y POSTTEST usan los mismos campos y filtros.

## Filtros y revisión de datos

- **Periodo:** últimas 7 jornadas, 30 jornadas o todo el historial local.
- **Fuente:** texto de origen registrado; actualmente las fichas se capturan manualmente por observación o herramienta indicada.
- **Versión:** versión de la APK que se registra al crear la ficha. “Sin versión” filtra registros antiguos sin ese campo.
- **PRETEST/POSTTEST:** filtro disponible en Proceso; el resumen comparativo conserva ambos grupos cuando está en “Todas”.
- **n:** muestra el número de observaciones usadas para cada resultado, que puede diferir entre tiempo, exactitud y oportunidad por datos incompletos.

Las tarjetas deben decir **Pendiente de medición** cuando el filtro no deja datos verificables. Las fichas se guardan solo en el almacenamiento Room del dispositivo en esta versión; no se sincronizan a Firestore y no se exportan automáticamente. Para evidencia compartible, conserva los artefactos de Profiler/Perfetto y transcribe sus referencias, evitando datos personales. La pérdida del dispositivo o desinstalación puede eliminar estas nuevas fichas locales; exportación y sincronización quedan pendientes.

## Precauciones metodológicas

- La pantalla no reemplaza ni declara validada la ficha observacional ni el instrumento aprobado por expertos.
- No registrar simulaciones de SmartPLS como observaciones de negocio o pruebas técnicas reales.
- No comparar PRETEST/POSTTEST si cambiaron las definiciones, elegibilidad, denominadores o procedimiento de toma de tiempo.
- Los datos comerciales agregados del dashboard existente siguen en su sección original y no son indicadores de calidad técnica.
