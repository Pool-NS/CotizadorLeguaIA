# Diagrama conceptual del desarrollo asistido por IA

El diagrama separa Codex (asistencia al desarrollo) de Gemini (función integrada en el producto).

```mermaid
flowchart TD
  Necesidad[Necesidad del negocio] --> Req[Análisis y priorización de requisitos]
  Req --> Dev[Desarrollador formula el prompt]
  Dev --> Prompt[Prompt con alcance y restricciones]
  Prompt --> Codex[Codex: apoyo al análisis y desarrollo]
  Codex --> Resp[Propuesta o respuesta de IA]
  Resp --> Revision[Revisión y edición humana]
  Revision -->|acepta o corrige| Integracion[Integración en rama de trabajo]
  Integracion --> Pruebas[Pruebas y análisis de calidad]
  Pruebas --> Evidencia[Registro de evidencia y commit]
  Evidencia --> Retro[Retroalimentación / mejora]
  Retro --> Req
  subgraph Producto[IA que ejecuta la aplicación]
    Persona[Trabajador escribe requerimiento] --> App[Android]
    App --> FastAPI[Backend FastAPI]
    FastAPI --> Gemini[Gemini propone campos]
    Gemini --> Humano[Persona revisa y corrige]
    Humano --> Cotiza[Reglas locales calculan cotización]
  end
```

La IA generativa apoya la interpretación textual dentro del producto. El precio resulta de parámetros comerciales configurados y reglas de dominio; su comunicación y aprobación quedan bajo control humano. La traza no representa una secuencia automática en la que Gemini modifica el código.
