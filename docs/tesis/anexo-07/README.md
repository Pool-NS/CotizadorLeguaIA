# Anexo 07. Documentación de ingeniería del software

**Proyecto:** CotizadorLeguaIA
**Investigación:** Aplicación móvil Android con apoyo de inteligencia artificial generativa para mejorar el proceso de cotización del negocio Leguía, Huancayo, 2026.
**Corte documental:** 28-11-2026. Esta rama documental se basa en `main` (`72801f8`). El código Android/Firebase descrito se verificó en el snapshot [commit `9c11c06`](https://github.com/Pool-NS/CotizadorLeguaIA/commit/9c11c06), propuesto en el PR funcional #19; ese código no se copia ni modifica en este PR exclusivo de documentación. La captura real de Inicio 1.5.1 está enlazada desde [informe-evidencias.md](informe-evidencias.md) al commit original `2c427c1`.

## Propósito y criterio de evidencia

Este anexo reúne lo que puede verificarse en el código, los archivos de configuración, las pruebas, el historial Git y una sesión local de Codex. No es una certificación ISO ni demuestra por sí mismo una mejora estadística del proceso comercial. “Implementado” significa que existe en el código; “verificado” requiere una ejecución o evidencia identificable; “pendiente” significa que aún falta esa comprobación.

La fuente de verdad para el estado del producto son los archivos del commit de código citado y los registros de ejecución enlazados. Los enlaces a artefactos fuera de esta carpeta apuntan al snapshot del PR funcional #19, no a archivos incluidos aquí. Léase junto con [`05-arquitectura-software.md`](05-arquitectura-software.md), [`08-implementacion.md`](08-implementacion.md) y [`informe-evidencias.md`](informe-evidencias.md).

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
