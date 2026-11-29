# 06. Desarrollo asistido por inteligencia artificial

## Dos usos de IA diferenciados

**Asistencia de desarrollo:** Codex se utilizó en una sesión local para análisis, cambios y documentación. La sesión recuperable no expone el modelo específico y Git conserva a Pool-NS como autor de los commits. Por ello, un commit puede vincularse a una solicitud del flujo por contexto, pero no se atribuye automáticamente su contenido a una respuesta de IA ni se afirma autoría automática.

**IA dentro del producto:** Gemini se invoca desde FastAPI para proponer estructura a partir del texto de requerimiento. Es una función de la app, separada de Codex. La persona debe validar la interpretación. Gemini no cotiza ni determina material suficiente.

## Evidencia disponible

Se revisó el repositorio, el historial Git y la sesión local de Codex titulada “Analizar repositorio CotizadorLegua”. Se recuperaron prompts completos de adjuntos que están asociados en mensajes de usuario de esa sesión y el prompt actual. Otros mensajes consisten en capturas, errores, preguntas o salidas de herramientas y no prueban ser prompts de implementación. Las sesiones de Codex son locales y el docente no puede abrirlas desde GitHub; los archivos aquí conservados permiten auditar el texto transcrito, pero no reemplazan un registro institucional firmado.

Los IDs `P-*` son etiquetas asignadas para esta documentación; no son identificadores nativos de Codex. La fecha se declara solo cuando el timestamp del mensaje pudo relacionarse con la fecha local de Bogotá. El modelo generativo específico no quedó registrado.

## Revisión humana y límites de atribución

Las instrucciones recuperadas piden auditoría, revisión humana, pruebas y no inventar precios/resultados. Los commits Git aparecen firmados por el usuario Pool-NS. No se encontró un log que separe cada sugerencia de IA de la edición humana posterior, por lo que esa modificación se marca “No separable con la evidencia disponible”. Las pruebas de cada funcionalidad se informan según registros de CI/documentación, sin atribuir su aprobación al prompt.

Ver la transcripción literal y su estado en [trazabilidad-prompts.md](trazabilidad-prompts.md) y la correspondencia con módulos en [matriz-trazabilidad.md](matriz-trazabilidad.md).
