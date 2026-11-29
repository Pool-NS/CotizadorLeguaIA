# 02. Planificación

## Enfoque de trabajo que puede sustentarse

El historial Git muestra cambios incrementales por tema (funciones, correcciones, documentación, CI y Firebase), con commits separados y verificaciones sucesivas. Por ello se describe un enfoque iterativo e incremental con prácticas de calidad/DevSecOps observables. No se afirma que el proyecto haya seguido Scrum: no se encontraron artefactos suficientes de sprints, roles, eventos o backlog Scrum.

## Secuencia observada

| Periodo | Línea de trabajo | Evidencia Git representativa |
|---|---|---|
| 2026-09-21 | Estructura Android inicial, Compose, Room y ViewModel | `af5d1df`, `82605ef` |
| 2026-10-05 | Tarifas, integración generativa y documentación de uso | `bc7e515`, `878e008`, `ef26565` |
| 2026-10-12 | Catálogo de demostración, backend y recolección de datos | `6edb622`, `fb61e29`, `12a2d52` |
| 2026-10-15 a 2026-10-26 | Seguridad, experiencia, CI y correcciones de calidad | `512896d`, `712f8c5`, `63c5387`, `a5f34be`, `72801f8` |
| 2026-11-19 | Auditoría de tesis y UX | `8b6ba6d`, `cc07eab` |
| 2026-11-25 a 2026-11-26 | Firebase, sincronización, despliegue de reglas y trazas | `f4be4c7`, `9b77ea5`, `ea52328`, `17d2184`, `9c11c06` |

Las fechas provienen de los metadatos del historial Git; no prueban por sí solas que una solicitud concreta causó un commit. La relación estricta entre prompt y commit está en [trazabilidad-prompts.md](trazabilidad-prompts.md).

## Herramientas detectadas

Git/GitHub Actions, Android Studio/Gradle, Kotlin, Jetpack Compose, Room, Firebase CLI/Emulator Suite, FastAPI, Python y pruebas unitarias. Codex aparece como herramienta de asistencia en una sesión local consultable; el modelo específico no queda registrado en la evidencia revisada. Gemini es una dependencia opcional del producto para interpretar requerimientos y no debe confundirse con la IA usada durante el desarrollo.

## Pendientes de planificación

No se encontró un cronograma aprobado, estimación de esfuerzo, registro completo de decisiones ni plan de muestras de campo. Para sustentar el capítulo IV se requiere un protocolo firmado/aprobado, criterios de inclusión y exclusión, instrumentos validados y registros reales anonimizados.
