# Anexo 07 — Backend FastAPI y evidencia de hosting

## Diagnóstico verificable del repositorio

El repositorio contiene `backend/api/app.py`, `backend/api/requirements.txt` y `render.yaml`. La configuración de Render apunta a `backend/api`, instala las dependencias fijadas y arranca FastAPI con Uvicorn en `0.0.0.0:$PORT`; `/health` está configurado como health check. El endpoint devuelve solo `ok` y `ai_configured`, nunca el valor de la clave. La integración Gemini lee `GEMINI_API_KEY` y `GEMINI_MODEL` del entorno del servidor.

La app Android construye la URL base desde `aiBackendUrl` para Debug y `aiBackendUrlRelease` para Release. El cliente agrega `/v1/interpret`; Gradle rechaza que la URL Release no use HTTPS. La clave Gemini no se incluye en la APK.

**Estado verificado el 2026-11-30:** Render creó el Blueprint `CotizadorLeguaIA` y el Web Service `cotizador-leguia-api` en el plan Free. El último deploy observado quedó **Live** desde la rama `main`, commit `72801f8` (`ci: retain CodeQL SARIF without GitHub Code Scanning`), con duración aproximada de 44,5 segundos. Render asignó `https://cotizador-leguia-api-bddr.onrender.com`.

Pruebas realizadas desde el navegador:

- `GET https://cotizador-leguia-api-bddr.onrender.com/health` devolvió HTTP 200 con `{"ok":true,"ai_configured":true}`.
- `POST https://cotizador-leguia-api-bddr.onrender.com/v1/interpret` con el texto ficticio `Quiero una carpa de 3 por 2 metros` devolvió HTTP 200. Gemini identificó `Carpas`, largo 3 m y ancho 2 m; dejó material como faltante, marcó ambigüedad sobre carpa abierta/cerrada y exigió revisión humana.
- Estos resultados acreditan el servicio en Render y una respuesta funcional de Gemini en la fecha indicada. No acreditan disponibilidad continua, despliegue de una APK Release ni una prueba desde un teléfono Android.

## Guía de despliegue en Render

1. Confirma que la rama/commit que contiene `render.yaml` y `backend/api/` esté disponible en GitHub. En Render abre el Dashboard y elige **New → Blueprint**; conecta `Pool-NS/CotizadorLeguaIA` y selecciona la rama que vas a evaluar.
2. Revisa la vista previa del Blueprint antes de confirmar: servicio `cotizador-leguia-api`, runtime Python, `Root Directory` `backend/api`, plan mostrado por Render, comando de compilación `pip install -r requirements.txt`, comando de inicio `uvicorn app:app --host 0.0.0.0 --port $PORT` y health check `/health`.
3. En **Environment**, crea `GEMINI_API_KEY` como variable secreta y pega allí la clave vigente de Google AI Studio. No la agregues a Git, `render.yaml`, `local.properties`, Android ni capturas. Configura `GEMINI_MODEL` con el modelo que el proyecto tiene aprobado y disponible. La clave compartida anteriormente en una conversación o imagen debe considerarse expuesta y revocarse antes de usarla.
4. Inicia el deploy desde Render y espera un estado **Live**. Copia la URL pública que muestra el panel; no adivines el subdominio por el nombre del servicio.
5. Abre `https://<URL-REAL-DE-RENDER>/health`. La respuesta esperada es `{"ok":true,"ai_configured":true}`. Esto acredita que el proceso está activo y detecta una variable no vacía; **no prueba que Gemini autorice la clave ni que una solicitud genere respuesta**.
6. Prueba el endpoint de interpretación con un requerimiento ficticio, sin datos de clientes:

   ```powershell
   $base = "https://<URL-REAL-DE-RENDER>"
   $body = @{ requirement = "Quiero una carpa de 3 por 2 metros" } | ConvertTo-Json
   Invoke-RestMethod -Method Post -Uri "$base/v1/interpret" -ContentType "application/json" -Body $body
   ```

   Guarda únicamente la respuesta estructurada, el código HTTP y la fecha. La respuesta debe requerir revisión humana y no debe incluir precio; el endpoint de Gemini interpreta campos, no decide tarifas ni stock.
7. En Android, coloca la misma URL base HTTPS en `aiBackendUrlRelease` dentro del `local.properties` local o en el secreto de compilación que use CI. No añadas `/health` ni `/v1/interpret`. Sincroniza Gradle, compila la variante que se probará e instala esa misma compilación; para pruebas Debug en teléfono utiliza el mecanismo local/TLS de desarrollo configurado para esa variante.
8. En el teléfono, abre una solicitud ficticia y pulsa **Interpretar con IA**. Comprueba el resultado propuesto, revisa el texto y las medidas en la pantalla, corrige lo necesario y confirma que el cálculo del precio sigue proviniendo de las tarifas Room. Prueba también la entrada manual si se corta la red.

## Qué mostrar al docente

Presenta evidencia de la misma versión y commit que probaste:

1. En Render: pantalla del servicio con nombre, estado **Live**, URL pública y último commit desplegado.
2. En Render: vista de variables mostrando solo los nombres (`GEMINI_API_KEY`, `GEMINI_MODEL`), ocultando todos los valores.
3. Respuesta JSON del endpoint `/health` con fecha de captura.
4. Resultado HTTP 200 y salida de `/v1/interpret` para una frase ficticia. Esa es la evidencia de una llamada de extremo a extremo al proveedor configurado; `/health` solo no basta.
5. En Android: pantalla **Acerca de** o versión, formulario de prueba, botón IA y campos interpretados, con el precio revisado/calculado desde la app. Anota versión, dispositivo, fecha, URL base y commit; oculta correo, claves y datos de clientes.
6. Logs de Render alrededor de la prueba, con cualquier contenido de solicitud o dato sensible oculto. El backend registra códigos de estado del proveedor y no debe capturarse información personal.

Una APK es el cliente Android: no aloja el servidor FastAPI y no debe contener la clave Gemini. Firebase Firestore almacena los documentos de la aplicación, pero tampoco ejecuta FastAPI. Para que la función Gemini opere desde un teléfono fuera de la red local, hace falta una URL HTTPS pública del backend (Render u otro hosting). La app puede seguir cotizando localmente con Room cuando el backend no esté disponible.

## Seguridad y limitaciones

El endpoint actual `/v1/interpret` no autentica ni aplica límite de uso por persona. Si se publica sin esos controles, terceros que conozcan la URL pueden consumir cuota del proyecto, aunque la clave permanezca protegida en Render. Trátalo como demostración temporal, no como servicio de producción multiusuario. Antes de uso con trabajadores, agrega autenticación, autorización, limitación de solicitudes, monitoreo, reglas de retención y controles de abuso. No compartas la URL como secreto: la URL pública no es una credencial.

La clave que se incluyó antes en el chat debe revocarse si aún está activa. Crear otra clave no protege el proyecto si también se copia a Git, a la APK, a capturas o mensajes. La configuración `sync: false` de Render permite introducir el valor sin guardarlo en el repositorio.

## Matriz de prueba y estado

| Prueba | Evidencia que debe guardarse | Estado comprobado en este trabajo |
|---|---|---|
| Render informa servicio Live y commit desplegado | Dashboard de Render: servicio `cotizador-leguia-api`, URL pública y commit `72801f8` | Verificado el 2026-11-30; captura descargable pendiente |
| `GET /health` responde `ok=true` y `ai_configured=true` | Respuesta JSON del host público | HTTP 200 verificado el 2026-11-30 |
| `POST /v1/interpret` devuelve campos | Solicitud ficticia y respuesta del endpoint | HTTP 200 verificado el 2026-11-30; requiere revisión humana |
| Android usa base HTTPS | `local.properties` local: `aiBackendUrl` y `aiBackendUrlRelease` | URL configurada localmente; archivo ignorado por Git |
| Android compila con URL HTTPS | Resultado `:app:assembleDebug` | Compilación Debug exitosa el 2026-11-30; no es una APK Release firmada |
| Android instalada y abierta | ADB: paquete `com.leguia.cotizadoria`, `versionName=1.5.1`, `versionCode=9`; revisión inmediata de `logcat` | Instalación de actualización y apertura correctas; no se detectó excepción fatal. No se envió una solicitud desde la interfaz durante esta comprobación |
| Android recibe interpretación real de Gemini desde la interfaz | Captura del teléfono con versión y respuesta | Pendiente: se verificó Gemini mediante `POST /v1/interpret` en Render, pero no se lanzó una solicitud desde la pantalla del teléfono |
| Pruebas automatizadas del backend | Resultado de `python -m unittest discover -s tests -v` | Se ejecutarán como prueba local del contrato/mocks; no acreditan deploy ni acceso real a Gemini |

## Referencias de implementación

- [`render.yaml`](../../render.yaml)
- [`app.py`](../../backend/api/app.py)
- [`requirements.txt`](../../backend/api/requirements.txt)
- [`BackendGenerativeAiClient.kt`](../../app/src/main/java/com/leguia/cotizadoria/ai/BackendGenerativeAiClient.kt)
- [`app/build.gradle.kts`](../../app/build.gradle.kts)
- [`Guía completa de despliegue`](../DEPLOY_RENDER.md)
