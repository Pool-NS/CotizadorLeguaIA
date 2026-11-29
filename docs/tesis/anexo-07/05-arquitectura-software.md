# 05. Arquitectura del software

## Arquitectura general actual

```mermaid
flowchart LR
  Persona[Trabajador / responsable] --> Android[App Android nativa]
  Android --> UI[Compose + Material 3]
  UI --> VM[CotizadorViewModel]
  VM --> Repo[CotizadorRepository]
  Repo --> DAO[Room DAOs]
  DAO --> Local[(Room / SQLite en teléfono)]
  VM --> Calculo[Dominio local: medidas, tarifas, flujo]
  VM -->|opcional: POST /v1/interpret| API[FastAPI]
  API -->|GEMINI_API_KEY solo en servidor| Gemini[Gemini]
  Android -->|sesión autenticada y sincronización opcional| Firebase[Firebase Auth + Firestore]
  Android --> Perf[Firebase Performance]
  Android --> Crash[Crashlytics]
  CI[GitHub Actions] --> Build[Pruebas / análisis / APK de ensayo]
  CI -. workflow manual configurado .-> Distribution[App Distribution]
```

## Android

`MainActivity` compone la aplicación, arma dependencias y gestiona destinos; no se encontró framework de inyección de dependencias. Las pantallas usan Jetpack Compose/Material 3. `CotizadorViewModel` coordina estado y acciones, repositorios encapsulan acceso local/cloud y el dominio mantiene cálculo, parser, duración y reglas. Room/SQLite es local por dispositivo; no hay una base multiusuario central que sustituya esa persistencia.

## Servicio de IA del producto

`BackendGenerativeAiClient` envía el requerimiento al endpoint configurable de FastAPI. `backend/api/app.py` valida y llama a Gemini desde servidor con `GEMINI_API_KEY`. La IA genera una interpretación estructurada que el trabajador debe revisar. La IA no aplica las tarifas, no decide el resultado comercial ni verifica suficiencia de stock.

## Firebase

Firebase Authentication identifica la sesión cloud. Firestore limita lectura/escritura a miembros autorizados de la organización y guarda solo campos operativos minimizados. WorkManager procesa sincronización diferida. Performance Monitoring tiene trazas personalizadas para operaciones; Crashlytics captura fallos. Esta telemetría no es equivalente a medición completa de CPU, RAM o bytes por operación.

## Seguridad y límites

El secreto de Gemini se configura en el backend, no en Android. Firestore requiere autenticación/membresía y prohíbe cambios que no están permitidos por reglas. La API FastAPI conserva limitaciones documentadas de autenticación y protección frente a abuso; Firebase y Room no hacen automáticamente multiusuario el endpoint Gemini. La configuración real de Render no se presume activa. Ver [auditoría del snapshot](https://github.com/Pool-NS/CotizadorLeguaIA/blob/2c427c1/docs/tesis/01_informe_auditoria.md) y [configuración Firebase](https://github.com/Pool-NS/CotizadorLeguaIA/blob/2c427c1/docs/firebase/CONFIGURACION_Y_DESPLIEGUE.md).
