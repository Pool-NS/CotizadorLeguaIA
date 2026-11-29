# Trazabilidad de prompts utilizados durante el desarrollo

## Alcance y método de revisión

Se revisaron los prompts pegados en la conversación, cuatro adjuntos recuperables y la sesión local de Codex titulada “Analizar repositorio CotizadorLegua”, cuyo directorio corresponde a este repositorio. Los IDs `P-*` son identificadores editoriales de este anexo, no IDs nativos de Codex. Las fechas se expresan en hora local de Bogotá cuando se pudieron verificar. El nombre del modelo de IA no se conservó en los registros revisados.

La matriz no afirma que la IA haya escrito un commit: Git muestra a Pool-NS como autor. Una asociación de contexto identifica que el prompt y el cambio se trataron en la misma sesión, pero no es atribución de autoría por archivo o línea. Cuando el texto es recuperable, se reproduce íntegro debajo. Mensajes de error, capturas y salidas de herramientas no se registran como prompts de desarrollo. No se incluyen credenciales, tokens ni datos personales.

La sesión local no es accesible desde GitHub para un docente externo. Este archivo conserva el texto recuperado y el historial público del repositorio permite contrastar fechas, archivos y commits; no equivale a un log firmado e inmutable de la herramienta.

## Resumen de verificación

| ID | Fecha verificable | Fase | Herramienta | Commit relacionado | Estado |
|---|---|---|---|---|---|
| P-INI-01 | 2026-10-05 | Análisis inicial | Codex, por contexto de la sesión | No atribuible | Mensaje directo recuperado de la sesión |
| P-UI-01 | No verificable | UX y flujo de la app | Codex, por contexto de la sesión | No atribuible | Texto íntegro recuperado; fecha y causalidad no verificables |
| P-AUD-01 | 2026-11-12 | Auditoría, seguridad, pruebas y documentación | Codex, por contexto de la sesión | No atribuible | Texto íntegro y fecha recuperados |
| P-FB-01 | 2026-11-26 | Firebase y eficiencia ISO/IEC 9126 | Codex, por contexto de la sesión | `9c11c06`, relación contextual, no prueba de autoría IA | Texto/fecha recuperados; requisitos pendientes indicados |
| P-ANEXO-01 | 2026-11-28 | Anexo 07 | Codex | Commit documental de esta rama | Texto recuperado; resultado revisable en este cambio |

## P-INI-01 — análisis del repositorio

**Prompt original literal:** “https://github.com/Pool-NS/CotizadorLeguaIA.git analizar ese link”.
**Resultado asociado:** se pidió analizar el repositorio. No se conserva una salida inicial íntegra ni un commit atribuible exclusivamente a esta petición.
**Revisión humana:** no reconstruible con precisión a partir del historial.

## P-UI-01 — mejora de interfaz, navegación y funcionalidad

**Fuente:** adjunto `Texto pegado.txt` recuperado de la conversación local. Fecha exacta de uso no verificable.
**Resultado asociado:** existen cambios de interfaz y flujo en el historial, pero no se encontró un nexo causal inequívoco entre el adjunto y un commit. Por eso no se atribuye `712f8c5` ni otro cambio a este prompt.
**Modificación humana:** el prompt solicita cambios y revisión, pero el diff no separa qué líneas provienen de una respuesta de IA.

~~~text
# MEJORAR LA INTERFAZ, NAVEGACIÓN Y FUNCIONALIDAD DE COTIZADORLEGUIA

Actúa como desarrollador Android senior, diseñador UI/UX especializado en Jetpack Compose, arquitecto de software Kotlin y especialista en aplicaciones empresariales.

Estoy desarrollando **CotizadorLeguaIA**, una aplicación Android para gestionar las cotizaciones del negocio Leguía. El proyecto forma parte de mi tesis de Ingeniería de Sistemas e Informática.

Repositorio: https://github.com/Pool-NS/CotizadorLeguaIA

Quiero mejorar la aplicación para que tenga una interfaz moderna, profesional, intuitiva y fácil de usar por trabajadores de un negocio real.

**IMPORTANTE:** No quiero solamente cambios estéticos. Necesito mejorar navegación, claridad de formularios, comportamiento, validaciones, conexión con IA, organización de datos y pruebas.

Antes de programar, inspecciona el código real y las pantallas existentes. No supongas que una función no existe solo porque no aparece en una captura.

## 1. REDISEÑAR EL MENÚ Y LA NAVEGACIÓN

Actualmente algunas funciones están concentradas en pantallas extensas, especialmente el panel del jefe, stock y tarifas.

Quiero:

- Un inicio organizado con accesos rápidos.
- Una navegación consistente con Jetpack Compose.
- Secciones claramente identificadas: Cotizar, Solicitudes, Inventario, Tarifas, Reportes y Administración.
- Barra inferior para las secciones más utilizadas, si encaja con la arquitectura actual.
- Menús de administración separados de las acciones operativas.
- Botones para regresar que conserven correctamente el estado.
- Evitar rutas duplicadas y pantallas innecesarias.
- Preservar permisos y roles existentes; no crear autenticación ficticia.

No agregues módulos que no aporten al proceso de cotización.

## 2. MEJORAR EL DISEÑO VISUAL

Mantén una identidad visual profesional utilizando el morado actual como color principal, pero mejora:

- Jerarquía visual.
- Espaciado entre campos.
- Tamaño de títulos.
- Contraste entre texto y fondo.
- Tipografía consistente.
- Bordes y tarjetas.
- Estados seleccionados de botones.
- Mensajes de confirmación y error.
- Indicadores de carga.
- Accesibilidad y tamaños de pulsación.
- Comportamiento con teclado abierto.
- Adaptación a diferentes tamaños de pantalla.
- Compatibilidad con modo claro y oscuro, cuando sea viable.

Evita tarjetas enormes con demasiado espacio vacío y formularios que parezcan una sola columna interminable.

Usa Material 3 y componentes reutilizables cuando corresponda.

## 3. REDISEÑAR EL INVENTARIO

En la pantalla «Nuevo ingreso» aparecen demasiados controles: material, sugerencias, categoría, cantidad, presentación y unidad.

Quiero separar claramente:

**A. Lista de inventario**

- Barra de búsqueda.
- Filtros por categoría.
- Nombre del material.
- Cantidad disponible con unidad.
- Estado del stock.
- Acceso al historial de movimientos.

**B. Registrar ingreso**

- Nombre del material.
- Categoría.
- Cantidad numérica.
- Unidad de medida.
- Presentación, si corresponde.
- Confirmación antes de guardar.

**C. Movimientos**

- Entradas.
- Salidas.
- Ajustes autorizados.
- Fecha y motivo.
- Historial consultable.

Validaciones importantes:

- No permitir cantidades negativas o cero.
- No sumar directamente unidades incompatibles.
- Distinguir metros, metros cuadrados, kilogramos, rollos y unidades.
- No fusionar materiales distintos por similitud de nombre.
- Evitar duplicados accidentales.
- No descontar stock automáticamente sin una regla de consumo aprobada.

Si el inventario se guarda únicamente en Room, informar que los datos pertenecen a ese dispositivo.

## 4. REORGANIZAR LA PANTALLA DE TARIFAS

Actualmente «Precios por medida» muestra una lista extensa de tarifas y formularios de configuración en la misma pantalla.

Quiero separarla en:

**Pantalla de consulta de tarifas**

- Buscador por material.
- Filtros por categoría.
- Filtros por tamaño.
- Tarifas agrupadas en una lista o tabla legible.
- Mostrar largo, ancho, material, tipo de servicio, importe y estado de aprobación.
- Acciones para consultar y editar tarifas, según permisos.

**Pantalla para agregar o modificar tarifa**

- Servicio.
- Tipo de producto, cuando corresponda.
- Material exacto.
- Largo.
- Ancho.
- Precio en soles.
- Estado de aprobación.
- Confirmación y validación antes de guardar.

Los tamaños frecuentes como 2 × 2, 2.5 × 2, 3 × 2 y 3 × 4 deben mostrarse como botones que no se corten horizontalmente.

No inventes tarifas, no cambies precios existentes y no declares que una tarifa es comercialmente aprobada sin evidencia.

Si se modifica un precio, conserva su trazabilidad y evita modificar retroactivamente cotizaciones históricas sin justificación.

## 5. MEJORAR EL FLUJO DE COTIZACIÓN

Quiero un flujo sencillo:

1. Seleccionar servicio.
2. Registrar el requerimiento del cliente.
3. Interpretar con IA, si está disponible, o ingresar manualmente.
4. Confirmar las medidas.
5. Elegir material.
6. Verificar tarifa.
7. Revisar el resumen.
8. Guardar cotización o solicitud pendiente.

No obligues a usar Gemini para cotizar.

Cuando falte un precio, mostrar:

«No existe una tarifa aprobada para esta combinación de servicio, material y medidas».

Ofrecer las acciones:
- Revisar datos.
- Guardar como pendiente.
- Solicitar configuración de tarifa al responsable.

Nunca inventar un precio aproximado como si fuese definitivo.

## 6. CORREGIR LA CONEXIÓN CON GEMINI

En mi celular aparece un error técnico de conexión hacia 10.0.2.2:8000.

Investiga la configuración del backend y distingue el uso de Android Emulator de un teléfono físico.

Necesito:

- URL del backend configurable por entorno.
- Configuración adecuada para desarrollo en emulador y dispositivo real.
- Manejo de tiempos de espera.
- Botón «Reintentar».
- Mensajes de error comprensibles.
- Ingreso manual como alternativa.
- Indicador de procesamiento de IA.
- Validación estricta de la respuesta.
- Confirmación humana de los datos interpretados.
- HTTPS y protección del backend para despliegues reales.

No expongas claves API, direcciones internas ni trazas técnicas al usuario final.

No intentes resolver el problema únicamente ocultando el mensaje de error: corrige también su causa.

## 7. MEJORAR EL RESUMEN DE COTIZACIÓN

La pantalla debe mostrar claramente:

- Código.
- Fecha.
- Servicio.
- Material.
- Medidas.
- Cantidad.
- Estado de la tarifa.
- Precio, solo cuando sea válido.
- Estado de disponibilidad de material.
- Observaciones.
- Responsable.

Diferenciar tres estados:

**Cotización lista:** todos los datos y reglas requeridos están validados.

**Cotización pendiente:** falta una tarifa, una medida u otra condición necesaria.

**Cotización que requiere revisión:** existen datos ambiguos o inconsistentes.

No afirmar que el material alcanza únicamente porque existe stock. La factibilidad debe depender de reglas de consumo válidas.

Agregar acciones claras para editar, guardar y consultar la cotización.

## 8. MEJORAR EL PANEL DEL JEFE

Actualmente se observan indicadores como solicitudes, pendientes, concretadas, conversión y valor final.

Quiero:

- Tarjetas más compactas y legibles.
- Indicadores basados en registros reales.
- Filtros por fechas.
- Listado de solicitudes recientes.
- Solicitudes pendientes destacadas.
- Información clara cuando no existan registros.
- Gráficos solo cuando haya datos válidos.
- Cálculo correcto de tasas y porcentajes.
- Exportación de datos cuando corresponda.

Si la base de datos es exclusivamente local, mostrarlo claramente.

No presentar métricas locales como indicadores de toda la empresa.

## 9. AGREGAR REGISTROS ÚTILES PARA MI TESIS

Mi investigación mide:

1. Tiempo de cotización.
2. Exactitud de la cotización.
3. Cumplimiento u oportunidad de respuesta.

Proponer una implementación que permita registrar:

- Identificador de solicitud.
- Fecha.
- Momento de inicio.
- Momento de finalización.
- Duración.
- Errores detectados.
- Correcciones realizadas.
- Estado de cumplimiento.
- Modalidad de cotización.
- Versión de la aplicación.

Las definiciones de inicio, finalización, error y cumplimiento deben corresponder a mis instrumentos aprobados. No modificarlas arbitrariamente.

Preparar una exportación CSV válida para análisis estadístico, protegiendo los datos personales.

No fabricar datos de pretest, posttest o clientes.

## 10. PRUEBAS AUTOMATIZADAS

Antes de modificar funcionalidades, revisa las pruebas existentes.

Agregar o mejorar pruebas de:

- Reglas de cotización.
- Validación de medidas.
- Tarifas.
- Inventario y unidades.
- Persistencia Room.
- Respuestas incorrectas de Gemini.
- Backend no disponible.
- Duplicación de operaciones.
- Navegación crítica.
- Cálculos de indicadores.

Para nuevas reglas, utiliza TDD cuando corresponda y conserva evidencia del ciclo RED–GREEN–REFACTOR.

Ejecuta compilación, pruebas y análisis estático. Reporta resultados reales sin inventarlos.

## 11. FORMA DE TRABAJO

Realiza los cambios por etapas:

**Etapa 1:** corregir la conexión con IA y los errores críticos.

**Etapa 2:** rediseñar el menú, navegación y estructura de las pantallas.

**Etapa 3:** mejorar inventario, tarifas y formularios.

**Etapa 4:** mejorar cotizaciones y panel del jefe.

**Etapa 5:** incorporar registros de indicadores, pruebas y documentación.

Trabaja en una rama nueva. No reemplaces toda la aplicación ni cambies su arquitectura sin necesidad.

Antes de cada etapa, indica qué modificarás y qué funciones podrían verse afectadas.

Al terminar cada etapa, entrega:

- Archivos modificados.
- Problemas corregidos.
- Capturas o descripción de pantallas modificadas.
- Resultado de compilación.
- Pruebas ejecutadas.
- Errores pendientes.

## RESULTADO FINAL

Quiero que CotizadorLeguaIA sea una aplicación Android visualmente profesional, sencilla de manejar y confiable para el negocio Leguía.

Prioriza la facilidad para crear cotizaciones correctas en pocos pasos, mantener tarifas aprobadas, registrar materiales sin errores y obtener evidencias verificables para la investigación.

**Comienza con una auditoría del estado actual y la Etapa 1. No intentes implementar todas las etapas en un único cambio masivo.**
~~~

## P-AUD-01 — auditoría técnica y mejoras de tesis

**Fuente y fecha:** adjunto recuperado y mensaje fechado 2026-11-12 en la sesión local de Codex.
**Resultado asociado:** la rama contiene auditoría de código, matrices, pruebas y documentación; las propias evidencias registran limitaciones y tareas pendientes. Los commits del periodo no se asignan causalmente a este prompt.
**Modificación humana:** no existe registro por línea o diff que divida salida de IA y edición de la persona desarrolladora.

~~~text
Actúa como arquitecto de software senior, desarrollador Android especializado en Kotlin y Jetpack Compose, ingeniero de pruebas y especialista en seguridad de aplicaciones.

Necesito mejorar mi proyecto **CotizadorLeguaIA**, que es la aplicación móvil Android desarrollada para mi tesis de Ingeniería de Sistemas e Informática de la Universidad Continental.

**Repositorio:** https://github.com/Pool-NS/CotizadorLeguaIA

**Título de la investigación:** Aplicación móvil Android con apoyo de inteligencia artificial generativa para mejorar el proceso de cotización del negocio Leguía, Huancayo, 2026.

### OBJETIVO

Mejorar la calidad, seguridad, funcionamiento, pruebas y trazabilidad de CotizadorLeguaIA, respetando su arquitectura y las funcionalidades existentes.

La investigación busca evaluar tres dimensiones:

1. Tiempo de cotización.
2. Exactitud de la cotización.
3. Cumplimiento u oportunidad de la cotización.

El desarrollo del software se documenta mediante un enfoque iterativo e incremental con prácticas DevSecOps.

### PRIMERA TAREA: AUDITORÍA DEL CÓDIGO

Antes de modificar cualquier archivo:

- Analiza la estructura completa del proyecto.
- Identifica la arquitectura realmente implementada.
- Revisa Kotlin, Jetpack Compose, Room, FastAPI y la integración con Gemini.
- Identifica problemas funcionales, riesgos de seguridad, duplicaciones y código difícil de mantener.
- Examina las pruebas existentes y la cobertura.
- Contrasta README, documentación y versión real de la aplicación.
- Identifica funcionalidades incompletas o simuladas.
- Entrega un resumen con archivos afectados, prioridad y justificación.

No declares como implementada ninguna función que únicamente esté documentada.

### SEGUNDA TAREA: MEJORAR EL PROCESO DE COTIZACIÓN

Revisa los componentes Pricing.kt, QuoteWorkflow.kt, AppDatabase.kt, repositorios y pantallas de cotización.

Implementa o mejora:

1. Validación de largo, ancho, altura y cantidades.
2. Prevención de medidas negativas, cero o valores imposibles.
3. Control de campos obligatorios según el servicio.
4. Mensajes comprensibles cuando falten datos.
5. Manejo correcto de tarifas no configuradas.
6. Confirmación de los datos antes de finalizar.
7. Separación entre la interpretación de Gemini y el cálculo comercial.
8. Registro de cambios y correcciones de las cotizaciones.
9. Control de duplicaciones accidentales.

Importante: no inventes tarifas comerciales, fórmulas, descuentos ni reglas de negocio. Las tarifas actuales deben identificarse como pendientes de aprobación cuando no exista evidencia válida.

### TERCERA TAREA: MEJORAR LA INTELIGENCIA ARTIFICIAL GENERATIVA

Revisa BackendGenerativeAiClient.kt y backend/api/app.py.

Necesito:

- Validación estricta de las respuestas estructuradas de Gemini.
- Control de valores inválidos, ausentes o ambiguos.
- Manejo de errores de conexión y tiempos de espera.
- Respuestas claras cuando el servicio de IA no esté disponible.
- Evitar que la IA invente precios, materiales o dimensiones.
- Confirmación humana obligatoria antes de utilizar los datos extraídos.
- Registro de las correcciones realizadas por el usuario.
- Protección contra entradas maliciosas o instrucciones que pretendan modificar las reglas comerciales.

La aplicación debe permitir continuar con el ingreso manual cuando Gemini falle.

### CUARTA TAREA: INDICADORES PARA MI TESIS

Implementa un mecanismo de registro de datos que facilite evaluar el efecto de la aplicación.

Necesito registrar, cuando corresponda:

- Código de la cotización.
- Fecha y hora.
- Modalidad de atención.
- Inicio y finalización del proceso.
- Duración total en segundos o minutos.
- Estado de la cotización.
- Errores identificados.
- Correcciones realizadas.
- Si el precio fue comunicado oportunamente.
- Origen de los datos y versión de la aplicación.

No modifiques la definición de los indicadores sin documentarlo y solicitar aprobación.

Evita registrar información personal innecesaria. No uses datos sintéticos como si fueran mediciones reales.

Prepara exportación CSV de los registros autorizados para facilitar el análisis estadístico del pretest y posttest. El registro automático de Android corresponde a la etapa con aplicación; no fabriques registros de la etapa manual.

### QUINTA TAREA: PRUEBAS Y TDD

Revisa todas las pruebas actuales.

Amplía las pruebas unitarias para:

- Cálculo de precios.
- Validación de dimensiones.
- Tarifas inexistentes.
- Requerimientos incompletos.
- Errores de Gemini.
- Persistencia en Room.
- Reglas comerciales.
- Consistencia de los indicadores.
- Manejo de errores de red.

Para funcionalidades nuevas, aplica TDD cuando sea viable y conserva evidencia del ciclo RED–GREEN–REFACTOR.

No afirmes que TDD fue utilizado históricamente si no existe evidencia en los commits.

Ejecuta las pruebas disponibles y reporta cuáles pasan, cuáles fallan y cuáles no pueden ejecutarse.

No cambies los resultados de las pruebas ni elimines controles únicamente para conseguir una compilación exitosa.

### SEXTA TAREA: SEGURIDAD

Revisa:

- Gestión de la clave Gemini.
- Autenticación y límites de uso del backend.
- Validación de solicitudes API.
- Configuración HTTPS.
- Registro seguro de errores.
- Permisos Android.
- Protección de datos almacenados.
- Dependencias vulnerables.

No incluyas claves, contraseñas ni tokens reales en el repositorio.

### SÉPTIMA TAREA: MEJORAR LA EXPERIENCIA DEL USUARIO

Sin cambiar innecesariamente el diseño visual:

- Simplifica el flujo de cotización.
- Mejora las validaciones y mensajes.
- Indica claramente los campos obligatorios.
- Muestra cuándo Gemini está procesando información.
- Permite corregir fácilmente los datos interpretados.
- Confirma cuándo una cotización ha sido guardada.
- Evita que una operación duplicada genere dos cotizaciones.

Prioriza un uso sencillo para trabajadores del negocio Leguía.

### OCTAVA TAREA: DOCUMENTACIÓN PARA MI TESIS

Actualiza la documentación técnica de acuerdo con lo realmente implementado:

- Arquitectura general.
- Componentes y responsabilidades.
- Flujo de cotización.
- Integración con IA generativa.
- Base de datos y persistencia.
- Metodología iterativa e incremental.
- Pruebas ejecutadas y resultados.
- Riesgos y limitaciones pendientes.
- Versión de la aplicación.
- Correspondencia entre requisitos, código y pruebas.

Genera una matriz de trazabilidad que relacione requisitos, componentes, pruebas y evidencias.

No inventes resultados preexperimentales, validaciones de expertos ni mejoras porcentuales del negocio.

### CONDICIONES IMPORTANTES

1. Trabaja sobre una rama nueva, sin sobrescribir directamente la rama principal.
2. Conserva las funcionalidades existentes.
3. Prioriza correcciones y mejoras sobre añadir módulos innecesarios.
4. No elimines Room, Compose, Kotlin ni FastAPI sin justificación técnica.
5. No incorpores datos ficticios como resultados científicos.
6. Realiza cambios pequeños y verificables.
7. Presenta qué archivos modificaste y por qué.
8. Ejecuta compilación, lint y pruebas cuando el entorno lo permita.
9. No afirmes que algo funciona si no pudo comprobarse.
10. Antes de cambios grandes de arquitectura o reglas de negocio, explica la propuesta y sus consecuencias.

### RESULTADO ESPERADO

Quiero una aplicación más estable, segura y fácil de usar, preparada para una evaluación académica y para realizar pruebas controladas con el negocio Leguía.

Al finalizar entrega:

- Resumen de mejoras implementadas.
- Lista de archivos modificados.
- Resultados reales de pruebas y cobertura.
- Problemas pendientes.
- Instrucciones de ejecución.
- Matriz de trazabilidad actualizada.
- Evidencias técnicas utilizables en el Anexo 7 de mi tesis.

Empieza auditando el estado actual del repositorio y realiza las mejoras por prioridad, comenzando por la confiabilidad del proceso de cotización.
~~~

## P-FB-01 — integración de Firebase y eficiencia ISO/IEC 9126

**Fuente y fecha:** adjunto recuperado y mensaje fechado 2026-11-26 en la sesión local de Codex.
**Resultado asociado:** el commit `9c11c06` en la misma sesión incluye consulta cloud, trazas y datos de duración. El enlace es contextual y auditable contra el diff, pero el metadato de Git acredita a Pool-NS como autor; no permite atribuir líneas a Codex. Las pruebas y pendientes están en `07-pruebas-validacion.md`.
**Modificación humana:** el historial no separa cambios sugeridos por IA de decisiones o ediciones humanas.
**Modelo:** no verificable; “Codex” es la herramienta identificable, no el nombre del modelo.

~~~text
Actúa como desarrollador Android senior, especialista en Firebase, rendimiento de aplicaciones móviles y calidad de software ISO/IEC 9126.

Estoy desarrollando CotizadorLeguaIA, una aplicación Android para gestionar cotizaciones mediante inteligencia artificial generativa. Mi proyecto ya tiene integración inicial con Firebase y se encuentra en la rama codex/firebase-integration.

Necesito implementar las siguientes mejoras sin perjudicar las funcionalidades existentes.

## 1. Mejorar el inicio de sesión

Agrega un ícono de ojo dentro del campo de contraseña.

Requisitos:
- La contraseña debe estar oculta por defecto.
- Al pulsar el ojo, debe mostrarse temporalmente.
- Al pulsarlo nuevamente, debe ocultarse.
- El cursor debe conservar su posición.
- Debe funcionar en inicio de sesión, registro y cambio de contraseña, si existen esas pantallas.
- Mantén el diseño visual actual.
- No guardes contraseñas en texto plano, registros ni Firestore.
- Verifica el funcionamiento con pruebas de interfaz.

## 2. Verificar que el sistema funcione con Firebase

Comprueba que las cotizaciones se guarden realmente en Cloud Firestore y puedan recuperarse desde otra sesión autorizada.

Revisa:
- Autenticación.
- Guardado de cotizaciones.
- Consulta de cotizaciones.
- Actualización de estados.
- Manejo de errores y pérdida de conexión.
- Reglas de seguridad.
- Identificación del usuario propietario.

No elimines los datos existentes ni cambies los nombres de los campos sin una migración justificada.

## 3. Cumplir con la eficiencia según ISO/IEC 9126

Mi docente exige demostrar las tres subcaracterísticas de eficiencia de la norma ISO/IEC 9126 mostradas en clase:

### A. Comportamiento en el tiempo

Implementa mediciones reales para conocer:

- Tiempo de inicio de la aplicación.
- Tiempo de respuesta al consultar cotizaciones.
- Tiempo de interpretación de una solicitud mediante Gemini.
- Tiempo de cálculo de una cotización.
- Tiempo de guardado y sincronización con Firestore.
- Tiempo total de elaboración de una cotización.

Usa mediciones monotónicas para las duraciones y marcas de tiempo para la trazabilidad.

Investiga por qué durationMillis aparece actualmente como null. Define y documenta exactamente qué intervalo mide ese campo.

### B. Utilización de recursos

Prepara pruebas reproducibles para medir:

- Consumo de CPU.
- Memoria RAM.
- Tráfico de red enviado y recibido.
- Comportamiento del dispositivo durante las cotizaciones.

Utiliza Android Studio Profiler, herramientas oficiales de Android y registros de pruebas verificables.

No confundas las métricas del teléfono con las métricas del servidor Firebase.

Documenta las condiciones: modelo de dispositivo, versión de Android, versión de aplicación, tipo de conexión y escenario de prueba.

### C. Cumplimiento de la eficiencia

Define requisitos no funcionales de rendimiento verificables y propón umbrales que yo pueda revisar y aprobar antes de ejecutar las pruebas.

Por ejemplo:
- Tiempo máximo de respuesta de una función.
- Límite de consumo de memoria durante un escenario.
- Comportamiento aceptable ante errores de red.
- Porcentaje de operaciones que cumplen los objetivos establecidos.

Después implementa pruebas y calcula el porcentaje de cumplimiento.

No inventes porcentajes ni declares cumplido un requisito que no haya sido medido.

## 4. Registros centralizados

Aprovecha Firebase para guardar registros de operaciones y resultados necesarios para la evaluación, sin exponer datos privados.

Los registros deben incluir, cuando corresponda:
- ID anónimo de operación.
- Fecha y hora.
- Tipo de operación.
- Duración.
- Estado de éxito o error.
- Versión de aplicación.
- Tipo de conexión.
- Dispositivo o categoría técnica del equipo.
- Identificador de escenario de prueba.

No almacenes contraseñas, claves de API ni información sensible innecesaria.

Implementa exportación a CSV para obtener datos reales que puedan analizarse estadísticamente.

## 5. Evidencias para mi tesis

Prepara documentación para el Anexo 7 que incluya:
- Arquitectura Android y Firebase.
- Evidencias del despliegue.
- Capturas de cotizaciones almacenadas en Firestore.
- Gráficos y tablas de comportamiento en el tiempo.
- Mediciones de CPU, RAM y red.
- Resultados de cumplimiento de eficiencia.
- Procedimiento para repetir cada prueba.

Relaciona cada evidencia con las tres subcaracterísticas de ISO/IEC 9126.

No presentes datos simulados como resultados reales.

## 6. Verificación final

Ejecuta:
- Compilación del proyecto.
- Pruebas unitarias.
- Pruebas de interfaz cuando sea posible.
- Lint.
- Pruebas de sincronización con Firestore.
- Pruebas técnicas de rendimiento.

Distingue explícitamente cuáles pruebas se ejecutaron y cuáles requieren un dispositivo físico o intervención manual.

Antes de modificar el proyecto, revisa la arquitectura y presenta un diagnóstico. Implementa los cambios por etapas y conserva las funcionalidades actuales.

Al finalizar, entrega una tabla de requisitos, estado de implementación, pruebas ejecutadas y evidencias disponibles.

Objetivo final: demostrar a mi docente que CotizadorLeguaIA es una aplicación Android conectada a servicios en la nube, funcional y evaluable mediante las tres subcaracterísticas de eficiencia del modelo ISO/IEC 9126.
~~~

## P-ANEXO-01 — documentación del Anexo 07

**Fuente y fecha:** adjunto recuperado y solicitud actual, 2026-11-28.
**Resultado asociado:** documentación generada en `docs/tesis/anexo-07/`. La revisión humana debe contrastar cada afirmación con los archivos y la evidencia indicada.
**Commit:** el commit que se cree en esta rama identifica el conjunto documental; no declara autoría autónoma de IA.

~~~text
Actúa como ingeniero de software especializado en desarrollo asistido por inteligencia artificial generativa y documentación académica de tesis de Ingeniería de Sistemas e Informática.

Estoy desarrollando el proyecto **CotizadorLeguaIA**, correspondiente a mi tesis de la Universidad Continental:

"Aplicación móvil Android con apoyo de inteligencia artificial generativa y analítica predictiva para mejorar el proceso de cotización del negocio Leguía, Huancayo, 2026".

Mi docente exige documentar completamente el **Anexo 07: Documentación de Ingeniería del Software**, demostrando cómo se desarrolló el aplicativo con asistencia de inteligencia artificial.

**OBJETIVO PRINCIPAL**

Analiza exhaustivamente mi repositorio actual, su código fuente, estructura de carpetas, documentación, historial Git, pruebas y configuraciones. A partir de las evidencias reales, crea y organiza la documentación técnica necesaria para sustentar el desarrollo asistido por IA.

**1. METODOLOGÍA DE DESARROLLO**

Documenta estas nueve fases:

1. Comprensión del negocio.
2. Planificación.
3. Ingeniería de requisitos.
4. Diseño y modelado del sistema.
5. Arquitectura del software.
6. Desarrollo asistido por inteligencia artificial generativa.
7. Pruebas y validación.
8. Implementación.
9. Mantenimiento y mejora continua.

No presentes Scrum como metodología principal. Describe únicamente las prácticas que realmente puedan sustentarse con el repositorio.

**2. DIAGRAMA CONCEPTUAL DE DESARROLLO CON IA**

Crea un diagrama conceptual en Mermaid que represente:

- Identificación de necesidades del negocio.
- Análisis de requisitos.
- Intervención del desarrollador.
- Construcción y envío de prompts.
- Respuestas y propuestas de la IA.
- Revisión y modificación humana.
- Integración del código.
- Pruebas y validación.
- Registro de evidencias.
- Retroalimentación y mejora continua.

Guarda el código Mermaid en un archivo Markdown y procura que GitHub pueda visualizarlo.

Diferencia claramente la IA empleada para asistir al desarrollo de la IA integrada en la aplicación.

**3. MATRIZ DE DOBLE ENTRADA**

Genera una matriz de trazabilidad que relacione:

- ID del requisito funcional o no funcional.
- Descripción del requisito.
- Módulo o funcionalidad.
- Fase de desarrollo.
- Archivos del código fuente.
- Funciones o clases implementadas.
- Prompt asociado, si existe evidencia.
- Prueba relacionada.
- Resultado verificable.
- Estado de implementación.

Utiliza únicamente información real del repositorio. Si alguna evidencia no existe, indica "No evidenciado".

**4. TRAZABILIDAD DE PROMPTS**

Crea un registro con:

- ID del prompt.
- Fecha, solo cuando sea verificable.
- Necesidad o problema abordado.
- Herramienta de IA utilizada, si está documentada.
- Texto original del prompt, cuando esté disponible.
- Resultado obtenido.
- Archivos relacionados.
- Modificaciones realizadas por el desarrollador, si son verificables.
- Pruebas ejecutadas.
- Commit relacionado, cuando exista.

IMPORTANTE: No inventes prompts históricos. Si no existe evidencia del prompt original, márcalo como "No recuperado". Puedes proponer prompts para actividades futuras, pero deben identificarse como propuestas, no como registros históricos.

**5. DOCUMENTACIÓN DE LAS NUEVE FASES**

Para cada fase incorpora:

- Objetivo.
- Actividades realizadas y verificables.
- Herramientas y tecnologías identificadas.
- Evidencias del repositorio.
- Archivos relacionados.
- Resultados alcanzados.
- Actividades pendientes.

**6. PRUEBAS Y VALIDACIÓN**

Identifica las pruebas existentes y registra sus resultados cuando puedan verificarse.

No declares pruebas aprobadas si no fueron ejecutadas o no existe evidencia de su ejecución.

**7. ESTRUCTURA DE DOCUMENTACIÓN**

Crea la carpeta:

`docs/tesis/anexo-07/`

Y organiza estos archivos:

- `README.md`
- `01-comprension-negocio.md`
- `02-planificacion.md`
- `03-ingenieria-requisitos.md`
- `04-diseno-modelado.md`
- `05-arquitectura-software.md`
- `06-desarrollo-asistido-ia.md`
- `07-pruebas-validacion.md`
- `08-implementacion.md`
- `09-mantenimiento-mejora.md`
- `diagrama-conceptual-ia.md`
- `matriz-trazabilidad.md`
- `trazabilidad-prompts.md`
- `informe-evidencias.md`

Si es posible, genera adicionalmente las matrices en CSV para poder abrirlas en Excel.

**8. REGLAS OBLIGATORIAS**

- No inventes funcionalidades ni evidencias.
- No modifiques el código funcional de la aplicación sin necesidad.
- No inventes fechas, resultados, capturas ni commits.
- No registres secretos, tokens, claves o datos personales.
- No atribuyas a la IA código cuyo origen no sea verificable.
- Diferencia claramente lo implementado, lo documentado y lo pendiente.
- Escribe la documentación en español académico claro.
- Evita frases genéricas; utiliza rutas y referencias concretas del código.
- Conserva la historia de Git y no fuerces cambios en ramas remotas.

**9. ENTREGA**

Primero inspecciona el proyecto y presenta un diagnóstico breve de las evidencias disponibles.

Después genera todos los archivos de documentación y comprueba que los enlaces internos y las referencias al código sean correctos.

Finalmente, presenta un resumen de los archivos creados, las evidencias encontradas y los pendientes que impiden considerar el Anexo 07 completamente sustentado.

Realiza un commit específico de documentación con el mensaje:

`docs: documentar anexo 07 y trazabilidad de desarrollo asistido por IA`

Si tienes acceso autorizado a GitHub y la configuración permite publicar cambios, sube el commit a una rama nueva llamada `docs/anexo-07-ia` y prepara una solicitud de incorporación (Pull Request) para mi revisión. No hagas merge automáticamente.
~~~

## Registros que no se atribuyen

En el historial local hay preguntas y mensajes con instrucciones de instalación, Firebase, SonarQube, datasets y calidad. Se excluyen del registro individual cuando el texto original no puede recuperarse con suficiente certeza o cuando son salida de terminal/capturas en vez de un prompt de desarrollo. La petición previa de análisis estadístico/SmartPLS no se transforma aquí en un prompt de Codex si no se encontró su origen exacto en el índice consultado.

## Relación con requisitos y evidencias

La columna “Prompt relacionado” de [matriz-trazabilidad.md](matriz-trazabilidad.md) enlaza estos IDs con funcionalidades. Las relaciones señalan contexto documental, no causalidad ni autoría. Para requisitos, pruebas y código consultar la matriz; para su estado consultar [informe-evidencias.md](informe-evidencias.md).
