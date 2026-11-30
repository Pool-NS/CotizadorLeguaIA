# Diagramas de arquitectura

Los diagramas describen componentes del código. La integración Firebase es opcional: se activa con `app/google-services.json` y `firebaseOrganizationId` local. El repositorio documenta un proyecto Firestore y una escritura de cotización verificada anteriormente; eso no equivale a que la sincronización de tarifas de esta rama esté desplegada. Las reglas y la colección `tariffs` añadidas aquí requieren revisión y despliegue explícito. Ver [configuración y despliegue Firebase](../firebase/CONFIGURACION_Y_DESPLIEGUE.md) y [sincronización de tarifas](../firebase/SINCRONIZACION_TARIFAS.md).

## Contexto del sistema

```mermaid
flowchart LR
    U[Trabajador o responsable] --> APP[App Android Cotizador Leguía]
    APP <--> ROOM[(Room / SQLite local por teléfono)]
    APP -->|Auth, cotizaciones y tarifas por organización; sesión y rol requeridos| FB[(Cloud Firestore opcional)]
    APP --> PERF[Performance Monitoring opcional]
    APP --> CRASH[Crashlytics opcional]
    CI[GitHub Actions manual] --> DIST[App Distribution opcional]
    APP -->|POST /v1/interpret cuando está habilitado| API[FastAPI]
    API -->|HTTPS con GEMINI_API_KEY del servidor| GEM[Gemini Developer API]
    API -. configuración de servicio .-> R[Render Web Service opcional]
    APP -. Debug: emulador / URL de desarrollo
    Release: solo endpoint HTTPS .-> API
    API -. No persiste cotizaciones .-> ROOM
```

## Capas Android observadas

```mermaid
flowchart TD
    MA[MainActivity: composición raíz, dependencias y destinos] --> S[Jetpack Compose + Material 3]
    S --> VM[CotizadorViewModel: estados Flow y acciones]
    VM --> REP[CotizadorRepository]
    REP --> DAO[Room DAOs]
    DAO --> DB[(SQLite: cotizador_leguia_db)]
    VM --> PRICE[Dominio: parser, flujo y cálculo de tarifas]
    VM --> AI[BackendGenerativeAiClient]
    AI --> NET[HttpURLConnection / JSON]
    S --> CSV[SAF: guardar CSV elegido por el usuario]
    S --> CLOUD[Acceso Firebase opcional]
    CLOUD --> AUTH[Firebase Authentication]
    CLOUD --> SYNC[WorkManager: sincronización con red]
    SYNC --> FSTORE[Firestore Rules: miembro activo; admin/owner publica tarifas]
    FSTORE --> TARIFFS[organizations/orgId/tariffs]
```

La inyección de dependencias y navegación son manuales desde `MainActivity`; no se encontró una librería DI ni un `NavController`. `rememberSaveableStateHolder` conserva estado Compose de destinos durante la navegación. Persistencia comercial y reglas de precios se resuelven en Room y dominio local.

Room mantiene las tarifas como fuente local para cotizar. La sincronización de tarifas incorpora una bandeja de salida y metadatos locales con migración aditiva 11→12; no borra tarifas existentes. Las tarifas sin documento remoto se publican mediante create-only; diferencias y revisiones remotas obsoletas quedan como conflictos. Firebase recibe una colección de tarifa vigente y conserva los campos de fecha y UID responsable; no recibe texto de clientes. Para cotizaciones, la sincronización existente conserva sus reglas separadas.

## Flujo de interpretación IA

```mermaid
sequenceDiagram
    actor W as Trabajador
    participant A as Android Compose
    participant V as ViewModel
    participant F as FastAPI
    participant G as Gemini
    W->>A: Escribe o dicta requerimiento
    A->>V: Solicitar interpretación
    V->>F: POST /v1/interpret {requirement}
    F->>F: Validar longitud 3..2000
    F->>G: Enviar prompt + esquema JSON + clave del servidor
    G-->>F: Campos estructurados
    F-->>V: Respuesta Pydantic validada
    V-->>A: Propuesta, faltantes y ambigüedades
    A-->>W: Permite revisar y corregir manualmente
    Note over A,G: IA no cotiza precio ni decide suficiencia de stock
```

Si el dispositivo está en modo sin conexión, la llamada IA no está habilitada y la persona completa los campos manualmente. Fallos del servicio deben permitir reintento o captura manual.

## Modelo de datos Room simplificado

```mermaid
erDiagram
    SERVICIO ||--o{ PARAMETRO_PRECIO : define
    SERVICIO ||--o{ COTIZACION : clasifica
    MATERIAL ||--o{ COTIZACION : referencia
    MATERIAL ||--o| STOCK : saldo
    MATERIAL ||--o{ MOVIMIENTO_STOCK : registra
    COTIZACION ||--o{ EVENTO_TRAZABILIDAD : traza
    COTIZACION ||--o{ REGISTRO_ERROR : observa
    COTIZACION ||--o| PROFORMA : puede_generar
    COTIZACION ||--o{ TRABAJO_PRODUCCION : puede_originar
    TRABAJO_PRODUCCION ||--o{ REQUERIMIENTO_MATERIAL : requiere
    MATERIAL ||--o{ REQUERIMIENTO_MATERIAL : asigna
    COTIZACION ||--o{ PREDICCION : prediccion_futura
    MATERIAL ||--o{ NECESIDAD_ABASTECIMIENTO : puede_requerir
    TRABAJO_PRODUCCION ||--o{ NECESIDAD_ABASTECIMIENTO : puede_vincular
```

`Prediccion`, `Proforma`, producción y abastecimiento están en el esquema, pero no todos tienen una pantalla o flujo operativo completo. La presencia de una entidad no demuestra que la funcionalidad esté implementada de extremo a extremo.
