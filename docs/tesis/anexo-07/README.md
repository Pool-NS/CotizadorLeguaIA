# Anexo 07. Documentación de ingeniería del software

**Proyecto:** CotizadorLeguaIA
**Investigación:** Aplicación móvil Android con apoyo de inteligencia artificial generativa para mejorar el proceso de cotización del negocio Leguía, Huancayo, 2026.
**Corte documental:** 28-11-2026. Código base revisado: `9c11c06` (`feat-firebase-metrics-and-evidence`), rama `codex/firebase-integration`. La documentación local de tesis y la captura `docs/tesis/evidencias/android-home-1.5.1.png` tenían cambios sin commit al iniciar este anexo; se incorporan a esta rama y se identifican como evidencia local.

## Propósito y criterio de evidencia

Este anexo reúne lo que puede verificarse en el código, los archivos de configuración, las pruebas, el historial Git y una sesión local de Codex. No es una certificación ISO ni demuestra por sí mismo una mejora estadística del proceso comercial. “Implementado” significa que existe en el código; “verificado” requiere una ejecución o evidencia identificable; “pendiente” significa que aún falta esa comprobación.

La fuente de verdad para el estado del producto son los archivos actuales del repositorio y los registros de ejecución citados. Algunos informes previos en `docs/tesis/` son fotografías del estado de una auditoría anterior y pueden no describir Firebase; léanse junto con [`05-arquitectura-software.md`](05-arquitectura-software.md), [`08-implementacion.md`](08-implementacion.md) y [`informe-evidencias.md`](informe-evidencias.md).

## Fases

1. [Comprensión del negocio](01-comprension-negocio.md)
2. [Planificación](02-planificacion.md)
3. [Ingeniería de requisitos](03-ingenieria-requisitos.md)
4. [Diseño y modelado](04-diseno-modelado.md)
5. [Arquitectura del software](05-arquitectura-software.md)
6. [Desarrollo asistido por IA](06-desarrollo-asistido-ia.md)
7. [Pruebas y validación](07-pruebas-validacion.md)
8. [Implementación](08-implementacion.md)
9. [Mantenimiento y mejora continua](09-mantenimiento-mejora.md)

## Trazabilidad transversal

- [Diagrama conceptual del desarrollo con IA](diagrama-conceptual-ia.md)
- [Matriz de requisitos, código, prompts y pruebas](matriz-trazabilidad.md)
- [Trazabilidad de prompts históricos recuperables](trazabilidad-prompts.md)
- [Informe y límites de las evidencias](informe-evidencias.md)
- [Matriz de trazabilidad en CSV](matriz-trazabilidad.csv)
- [Matriz de prompts en CSV](trazabilidad-prompts.csv)

## Fuentes del repositorio

Código Android: `app/src/main/java/com/leguia/cotizadoria/`; API: `backend/api/`; pruebas: `app/src/test/`, `app/src/androidTest/`, `backend/api/tests/` y `firebase-tests/`. Los informes de auditoría, indicadores, eficiencia y Firebase se encuentran en `docs/tesis/`, `docs/firebase/` y `qa/firebase/`.

El nombre de un test case o de una plantilla no demuestra que ese caso se ejecutó ni que contenga datos reales. No se incorporan secretos, credenciales, texto libre de clientes ni datos simulados como resultados de campo.
