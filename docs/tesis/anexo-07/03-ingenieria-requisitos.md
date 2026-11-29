# 03. Ingeniería de requisitos

Los requisitos siguientes resumen comportamiento visible en el código y documentación actual. La matriz extensa está en [matriz-trazabilidad.md](matriz-trazabilidad.md). Los identificadores `RF-*` y `RNF-*` son etiquetas documentales creadas para ordenar la evidencia; no se presentan como IDs originales de una ERS aprobada.

## Requisitos funcionales identificados

- Capturar servicio, requerimiento, dimensiones y material con validación y revisión humana (`RF-01`, `RF-02`).
- Interpretar opcionalmente texto mediante backend FastAPI/Gemini; continuar manualmente ante fallo (`RF-03`).
- Calcular precios solo con parámetros existentes; una tarifa ausente no debe inventarse (`RF-04`).
- Guardar cotizaciones y movimientos en Room; exportar registros locales minimizados a CSV (`RF-05`, `RF-08`).
- Consultar inventario, registrar ingreso/ajuste y mostrar resumen (`RF-06`).
- Autenticar acceso cloud, sincronizar nuevas cotizaciones y consultar registros minimizados autorizados (`RF-07`).
- Medir marcas de inicio y confirmación declarada de comunicación, y calcular duración monotónica para nuevas operaciones (`RF-09`).

## Requisitos no funcionales

- Minimizar los campos enviados a Firestore, autenticar y aplicar reglas por membresía (`RNF-01`).
- Conservar almacenamiento local y no depender de la nube para el cálculo comercial básico (`RNF-02`).
- Medir tiempos de operaciones seleccionadas mediante Firebase Performance; no interpretarlos como medición de CPU/RAM (`RNF-03`).
- Mantener requisitos verificables de rendimiento pendientes de aprobación de umbrales (`RNF-04`).
- No guardar secretos API dentro del APK ni en Git; Gemini se consulta desde FastAPI (`RNF-05`).

## Aprobación metodológica

Los requisitos técnicos no reemplazan las dimensiones metodológicas. La exactitud requiere una revisión independiente; oportunidad requiere denominador de solicitudes elegibles; y los registros Android corresponden a la intervención con app. La fase pretest no se fabrica desde la app. Ver [datos e indicadores del snapshot funcional](https://github.com/Pool-NS/CotizadorLeguaIA/blob/2c427c1/docs/tesis/03_datos_e_indicadores.md) y [plan de medición](https://github.com/Pool-NS/CotizadorLeguaIA/blob/2c427c1/qa/firebase/plan-medicion-eficiencia.md).
