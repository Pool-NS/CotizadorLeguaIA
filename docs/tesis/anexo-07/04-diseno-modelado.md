# 04. Diseño y modelado

## Flujo funcional

1. La persona selecciona el servicio e introduce o dicta el requerimiento.
2. De forma opcional, Android envía el texto al backend para extraer campos; el usuario revisa y corrige la propuesta.
3. La app valida campos y consulta las tarifas locales configuradas. Si no hay una tarifa aplicable, no presenta un importe inventado.
4. La cotización se guarda en Room con trazabilidad; si hay sesión cloud autorizada, la sincronización es diferida.
5. El dashboard local presenta métricas que tienen datos y exportación disponible; métricas sin captura independiente se identifican como no medidas.

## Modelo de datos

Room/SQLite contiene entidades de servicios, materiales, parámetros de precio, cotizaciones, eventos, errores, inventario y entidades de flujo de trabajo. El esquema actual del código es versión 11, con migraciones declaradas de 2→3 hasta 10→11; no se debe concluir compatibilidad con esquema 1 sin migración documentada. Las entidades no implican por sí solas que cada flujo esté expuesto o completo en la interfaz.

La entidad `CotizacionEntity` conserva marcas de tiempo y, desde la migración correspondiente, duración monotónica nullable. Firebase sincroniza un subconjunto de datos de cotizaciones nuevas. No se copia el texto libre del requerimiento. Las reglas y el modelo de nube se describen en `firestore.rules`, `firebase.json` y `docs/firebase/CONFIGURACION_Y_DESPLIEGUE.md`.

## Decisiones observables

- El cálculo de precios se separa de la interpretación IA en `domain/Pricing.kt` y `ai/`.
- La persistencia local se realiza con entidades/DAO Room; Firestore es una copia cloud restringida, no el reemplazo de Room.
- El inventario registra movimientos, pero no descuenta consumo automáticamente por cotización.
- El flujo de estados no sincroniza arbitrariamente cambios cloud cuando las reglas son create-only.

Para diagramas de componentes y datos, consultar [arquitectura](05-arquitectura-software.md) y [diagrama conceptual de IA](diagrama-conceptual-ia.md).
