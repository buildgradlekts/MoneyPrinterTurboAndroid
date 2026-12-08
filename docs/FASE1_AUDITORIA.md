# MoneyPrinterTurbo → Android nativo

## Fase 1 — Auditoría de ingeniería inversa y plan de adaptación

> Estado: **solo auditoría**. No se ha reescrito ni generado código de la aplicación todavía.
> Fecha: 2026-12-08. Versión auditada: **MoneyPrinterTurbo v1.3.12** (commit `eebdcbc7eaa3fe9b9a1c6df1d2f7cc9a3a381375`, release `chore: release v1.3.12`).
> Licencia original: MIT, Copyright (c) 2024 Harry.

---

## 0. Resumen ejecutivo

- El archivo adjunto `MoneyPrinterTurbo-Desktop-ubuntu-x64.zip` (552 400 942 bytes, MD5 `f68167321cfe4e045e285e0957b73896`) **no es el repositorio fuente plano**: es un bundle de escritorio Ubuntu x64 autocontenido, empaquetado con **Tauri 2.12.7** (shell Rust) + **Python 3.11 embebido** + **FFmpeg/FFprobe** binarios de ~172 MB.
- El **código fuente Python real de la aplicación** sí viaja dentro del ZIP, en `MoneyPrinterTurbo/lib/MoneyPrinterTurbo/python/lib/python3.11/site-packages/` (`app/` y `webui/`), junto con fuentes (`app/_assets/resource/fonts/`, ~142 MB) y música de muestra (`app/_assets/resource/songs/`, ~56 MB).
- Verificación por comparación de árboles: el código embebido es **idéntico** al clon de `https://github.com/harry0703/MoneyPrinterTurbo` en el commit `eebdcbc` (v1.3.12). Únicas variaciones: assets del wheel (`_assets/`), copia de `cli.py` para el wheel y `._init_.py` (artefacto macOS). En el repo también existe `webui/.streamlit/`.
- La arquitectura original: **monolito Python con tres frentes de entrada** (WebUI Streamlit, API REST FastAPI, CLI) que convergen en un **orquestador de tareas** (`app/services/task.py`) sobre un **pipeline de vídeo** (`app/services/video.py`) que por defecto delega en un backend `RenderBackend` (`app/services/render_backend.py`) que a su vez llama a **MoviePy 2.2.1** + **FFmpeg**.
- Para Android se requiere una **reimplementación funcional**: Python/Streamlit/MoviePy/faster-whisper/CTranslate2 no son viables en un APK. Las ideas, prompts, algoritmos y contratos de datos se conservan; las librerías se sustituyen por equivalentes nativos.

---

## 1. Inventario del ZIP entregado

| Concepto | Valor |
|---|---:|
| Archivo | `/data/user/0/ai.antigem/files/home/.antigem/uploads/0593fc1bfad24e9d/MoneyPrinterTurbo-Desktop-ubuntu-x64.zip` |
| Tamaño archivo | 552 400 942 bytes (~527 MiB) |
| Entradas ZIP | 27 318 |
| Tamaño descomprimido | ~1,48 GB |
| Comprimido | ~543 MB |
| Paquetes Python (`dist-info`) | 123 |

```
MoneyPrinterTurbo/
├── bin/
│   └── mpt-desktop                    # 11,4 MB (ELF x86-64): shell Tauri (Rust) que
│                                     #   arranca el backend Streamlit (backend.py)
└── lib/MoneyPrinterTurbo/
    ├── backend.py                     # 2,8 KB: entrypoint Streamlit para escritorio
    ├── tools/
    │   ├── ffmpeg                     # 79,8 MB
    │   └── ffprobe                    # 91,7 MB
    └── python/
        ├── bin/ (python3.11, pip, idel...)
        ├── include/python3.11/
        ├── lib/python3.11/  (+ libtcl/libtk, libpython...)
        │   ├── stdlib/
        │   ├── site-packages/        # <--- aquí: dependencias + app/ + webui/
        │   │   ├── app/               # backend real de la aplicación
        │   │   ├── webui/             # frontend Streamlit real
        │   │   ├── mpt-1.3.12.dist-info/
        │   │   └── ... 123 dist-info en total
        │   └── ...
        └── ...
```

Categorías (descomprimido): `site-packages` 23 111 ficheros / 1226 MB; libs runtime y Tk 3159 / 54,9 MB; ffmpeg+ffprobe 2 / 171,5 MB; stdlib 851 / 17,8 MB; launcher 2 / 11,4 MB; headers 193 / 0,9 MB.

**Nota de empaquetado:** el ZIP solo refleja la variante *desktop Ubuntu x64*. Fuentes y música se copian dentro de `app/_assets/resource/...`; el backend resuelve rutas con `app/paths.py` y `app/desktop_storage.py`.

---

## 2. Verificación ZIP ↔ GitHub

| Comprobación | Resultado |
|---|---|
| `diff -rq repo/app <-> ZIP/site-packages/app` | Solo diferencias de empaquetado (`_assets/`, `cli.py` del wheel, `._init_.py`) |
| `diff -rq repo/webui <-> ZIP/site-packages/webui` | Solo `.streamlit/` |
| Versión | 1.3.12 en repo, wheel y dist-info |
| Commit upstream | `eebdcbc7eaa3fe9b9a1c6df1d2f7cc9a3a381375` (2026-12-08) |

**Conclusión:** no hay código oculto ni versión distinta en el bundle; la auditoría puede realizarse sobre el repo público con fidelidad.

---

## 3. Árbol completo de carpetas del repositorio (v1.3.12)

```
MoneyPrinterTurbo/
├── .github/               (ISSUE_TEMPLATE/, workflows/)
├── app/                   # backend Python
│   ├── __init__.py  __main__.py  asgi.py  cli.py  desktop_storage.py
│   ├── launcher.py  paths.py  router.py
│   ├── config/            (config.py, __init__.py)
│   ├── controllers/       (base.py, ping.py, manager/, v1/)
│   ├── models/            (const.py, exception.py, llm_provider.py, schema.py)
│   ├── services/          (aigei bgm cache_manager chatgpt_* codex_* elevenlabs_music
│   │                       generation_progress infistar_video jalapeno_video kimi_code_oauth
│   │                       llm loomloom material material_cache material_upload
│   │                       metaso_minimax modelflare_video muapi ofox render_backend sonilo
│   │                       state subtitle task task_artifacts twelvelabs upload_post useapi
│   │                       version_checker video video_orientation video_project
│   │                       video_task_download voice volcengine_seedance webui_task)
│   │   ├── data/  utils/  (+ utils/subtitle_shaping.py, utils/video_effects.py)
│   └── utils/             (file_security.py logging_utils.py request_logging.py
│                           subtitle_reader.py subtitle_writer.py utils.py)
├── desktop/               (backend.py build-*.sh|ps1 README.md branding/ ui/ src-tauri/)
├── docs/                  (MoneyPrinterTurbo.ipynb api.jpg artifact-metadata.md chatgpt-provider.md
│                          codex-provider.md diagnostic-logging.md docker-config-note.md
│                          local-image-server/ loomloom/ packaging.md pypi-description.md
│                          release-notes-v1.3.9/10/11/12.md security/ skill/ sponsors/
│                          validation/ video-projects.md voice-list.txt webui*.jpg)
├── resource/              (fonts/ ~142MB, songs/ ~56MB, public/)
├── scripts/
├── test/                  (README.md __init__.py resources/ services/ test_*.py)
├── webui/                 (Main.py 9977, chatgpt_*.py, codex_*.py, kimi_login.py,
│                          settings_providers.py, styles.css, desktop.css, .streamlit/, i18n/)
├── cli.py                 # CLI ~1900 líneas
├── main.py                # arranque WebUI
├── config.example.toml   # plantilla config (~970 líneas)
├── pyproject.toml  requirements*.txt  uv.lock  Dockerfile*  docker-compose*.yml
├── LICENSE (MIT)  README*.md  docs/
```

---

## 4. Informe de ingeniería inversa

### 4.0 Inventario de funcionalidades (implementadas y verificadas en código)

Funcionalidades de la versión auditada v1.3.12, con referencia al código que las implementa:

- **Creación de contenido**: generación automática de guion por LLM (sujeto + tema + párrafos), generación de términos/prompts de material (batch de keywords), entrada manual de guion.
- **Modelos de IA / proveedores de guion**: Kimi/Moonshot, OpenAI, Anthropic/Claude, Gemini, DeepSeek, Alibaba Tongyi Qianwen (DashScope), Azure OpenAI, Volcengine Ark, xAI Grok, MiniMax, Muse Spark, 讯飞星火, MiMo, APIXO, APINEBULA, Modelflare, ModelGo, Infistar, Fluxion, Cheaper Inference, Requesty, FutureInfra, Y-API, Opper, onomeo, EmpirioLabs, Runcrate, CloudGPU, cheapaimodel, ShengSuanYun, APIMart, Cloudflare AI Gateway, ModelScope, AIHubMix, AIML API, EvoLink, OpenRouter, API Route, Kimi Code, OpenAI Codex, ChatGPT Native OAuth, Ollama, Claude Code subscription, OneAPI, LiteLLM, Groq, Pollinations, etc. (ver `app/services/llm.py`, `app/models/llm_provider.py`, `app/services/chatgpt_*`, `codex_*`, `kimi_code_oauth.py`).
- **Generación de materiales**: stock Pexels/Pixabay/Coverr, búsqueda y descarga vía proveedores sponsors (Aigei, MiniMax H3, LoomLoom, Infistar/Jalapeno, Seedance, WaveSpeed, OFox, Modelflare, MuAPI, useapi, OpenAI-compatible, Codex image, TwelveLabs reorden), generación de vídeo por IA (Seedance, Kling, Wan, HappyHorse, MiniMax H3, Gen-3…), generación de imagen (OpenAI-compatible, Codex/GPT, SDXL local via servidor local). Ajuste de clip duration, speed, transiciones, fit mode, image motion, matching materials↔script.
- **Audio**: TTS (Edge TTS, Azure V1/V2, SiliconFlow, Gemini, MiMo, MiniMax, ElevenLabs, Chatterbox, Kokoro, Fish Audio, VoxCPM), modo sin voz, upload de audio, volumen, rate, pausas (`[pause: …]`), clonación por referencia (VoxCPM), BGM (random, presets, uploads, Sonilo, ElevenLabs Music).
- **Subtítulos**: generados desde TTS o Whisper (`edge`/`whisper`), edición de cues, alineación con guion, estilos (posición, display mode, animación spring, fuente, color, borde, tamaño, background, RTL shaping), export SRT/VTT.
- **Render**: combinación de clips, concat ffmpeg, codec fallback (libx264), BT.709, yuv420p, safety margin, BGM mixing, final MP4 (aspect portrait/landscape/square, 1080×1920 / 1920×1080 / 1080×1080).
- **Publicación**: cross-post a TikTok/Instagram/Facebook con generación de metadata (LLM), estados pending/processing/complete/failed, reintentos.
- **Productos/UX**: batch (count up to 5, batch manifests), task history, API keys import/export/restore, progress stages, offline local resources, desktop (Tauri + Streamlit backend).

### 4.1 Arquitectura original

Capas y responsabilidades:

1. **Fronteras**: `webui/Main.py` (Streamlit, ~10 000 líneas: UI completa), `app/router.py` + `app/controllers/**` (REST: script, audio, subtitle, materials, tasks, social metadata), `cli.py` (argparse: `--script`, `--audio`, `--subtitle`, `--materials`, `--bgm`, `--output`, `--count`, batch manifests…).
2. **Servicio central**: `app/services/task.py` — orquestación por fases con estados (`TASK_STATE_PROCESSING=4`, `TASK_STATE_COMPLETE=1`, `TASK_STATE_FAILED=-1`; cross-post: `pending/processing/complete/failed`), progreso 5→10→20→30→40→50→100, `failed_stage`, `TaskOwnershipLostError`, `TaskDirectoryLockError` (file lock con `FileLock`, `task_directory_lock(task_id, timeout=0)`), pool de cross-post (`ThreadPoolExecutor(max_workers=2)` con `BoundedSemaphore` de pendientes), reintentos con backoff para escrituras de estado.
3. **Backend de render**: `app/services/render_backend.py` (`RenderBackend` Protocol con `combine_videos(...)` y `generate_video(...)`; `LocalMoviePyBackend` implementación por defecto = delegación transparente a `app/services/video`). Este es el **hueco de sustitución** natural para Android (Media3 / FFmpegKit).
4. **Infraestructura**: estado en memoria (`MemoryState`) o Redis (`RedisState`); caché de vídeos (`cache_manager.py`: `VideoCacheStats`, `VideoCacheCleanupResult`, `clean_video_cache`, expiración por `max_age_days`, candidatos de limpieza); lock por tarea para evitar colisiones multi-instancia.

### 4.2 Módulos y responsabilidades (inventario)

| Módulo | Archivo(s) | Responsabilidad |
|---|---|---|
| Configuración | `app/config/config.py`, `config.example.toml` (~970 líneas) | Lectura `config.toml`; secciones `[diagnostics]`, `[app]`, `[whisper]`, `[proxy]`, `[azure]`, `[siliconflow]`, `[minimax_tts]`, `[elevenlabs]`, `[chatterbox]`, `[kokoro]`, `[fish_audio]`, `[voxcpm]`, `[ui]` |
| Frontera API | `app/controllers/v1/video.py` (646), `llm.py` (79), `manager/*` | Endpoints REST, validación, respuesta JSON de tarea |
| Pipeline tareas | `app/services/task.py` (2214) | Fases: script → terms → audio → subtitle → materials → final; cross-posting |
| Generación de guion | `app/services/llm.py` (1607), `app/models/llm_provider.py` (765) | Prompts, providers, `VideoScriptParams`, `VideoTermsParams` |
| Materiales | `app/services/material.py` (3780), `material_cache.py`, `material_upload.py`, `upload_post.py` | Búsqueda (Pexels/Pixabay/Coverr/…), descarga, caché, `source_usage` |
| TTS / audio | `app/services/voice.py` (4025) | Todos los TTS (ver §4.3), silencio, volumen, concat, ffmpeg |
| Subtítulos | `app/services/subtitle.py` (644), `utils/subtitle_shaping.py`, `utils/subtitle_reader.py/writer.py` | TTS cues o Whisper; alineación con guion; shaping RTL; estilos |
| Render/BGM | `app/services/video.py` (2223), `render_backend.py`, `bgm.py` (464), `services/bgm.py`, `video_effects.py`, `video_orientation.py` | Composición MoviePy/FFmpeg, BGM, efectos, orientación |
| Utilidades | `app/utils/*` | Seguridad de rutas, logging sin secretos, subtítulos writer/reader |

### 4.3 Algoritmos de generación (detalles verificados en código)

- **Guion**: LLM con prompt de sistema (hasta 8 000 chars) + prompt de usuario (2 000 chars); generación por párrafos (`paragraph_number` 1–10); salida `VideoScriptData { video_script }`; términos (`VideoTermsParams`, keywords, `amount` 1–50).
- **Voz**: `generate_audio` en task; TTS con SubMaker (fonte/ cues con timings) y/o streaming; Edge TTS con etiquetas `[pause: 2s]` (`_EDGE_SCRIPT_SUBTAG_VOICE` regex), timeos totales (600 s), `_tts_with_pauses`; Edge V1, Azure V1/V2, SiliconFlow, Gemini, MiMo, MiniMax, ElevenLabs, Chatterbox, Kokoro, Fish Audio, VoxCPM (SSE + referencia de audio); silencio sin voz (`estimate_no_voice_duration`); normalización de volumen (`apply_audio_volume`, pydub/ffmpeg `volume`); concat de audio (`_concat_audio_files`); conversión de rate (`convert_rate_to_percent`).
- **Subtítulos**: generados desde cues TTS (`create_subtitle`, `SubMaker`) o Whisper (`faster_whisper`, modelo `whisper-{model_size}` con `device`/`compute_type`/`initial_prompt` de `[whisper]`); alineación guion↔subtítulos con similitud/Levenshtein (`levenshtein_distance`, `_prefix_similarity`, `_starts_both_lines`, `_cut_cues`, `_align`, `correct`); animación spring (`_apply_subtitle_spring_animation`, `_scale_subtitle_frame_on_canvas`, `_get_subtitle_spring_scale`, `_subtitle_frame`), margen de duración requerida `audio_duration + 0,1 s` (`_VIDEO_DURATION_SAFETY_MARGIN`), wrapping de texto, fondo redondeado, stroke padding por línea (`stroke_padding`), shaping RTL mediante `khatt` + fallback de fuentes.
- **Composición**: aspectos soportados: portrait `9:16 (1080×1920)`, landscape `16:9 (1920×1080)`, square `1:1 (1080×1080)`; fit mode `cover` (rellenar/crop); image motion `zoom` (con `_smooth_zoom_clip`); concat mode `random|sequential`; transiciones; clip duration (1–15 s, ge=1), clip speed (`normalize_clip_speed`); ffmpeg concat vía list file `file 'path'` + `ffmpeg -nostdin -y -f concat -safe 0 -i list -c:v <codec> -threads N -vf BT.709 -pix_fmt yuv420p [-t max] staged + `os.replace` (publicación atómica); codec preferido `libx264` con fallback a `_DEFAULT_VIDEO_CODEC`, disponibilidad comprobada con ffprobe (`_ffmpeg_encoder_exists`), deshabilitación en runtime (`_runtime_disabled_video_codecs`), heartbeat de progreso (`_run_concat_with_heartbeat`, `_stage_heartbeat`), timeout handling.
- **BGM**: tipos `random`, presets, uploads locales, Sonilo, ElevenLabs Music; mezcla con volumen (`bgm_volume`).

### 4.4 Gestión de tareas, temporales y consumo de memoria

- Fases con progreso y `failed_stage`; escritura de estado idempotente con reintentos (3 intentos, backoff 0,1 s).
- Temporales: escritura de salida vía archivo staged `.ffmpeg-concat-*` + `os.replace` (publicación atómica), `tempfile.TemporaryDirectory(prefix="whisper-transcript-")`, `tempfile.NamedTemporaryFile` para concat list, `delete_files` en `finally`.
- Memoria: MoviePy abre clips con `AudioFileClip`/`VideoFileClip` y los cierra con `close_clip`; lectura de audio de clip antes de close (`combine_videos` cierra tras leer duración); `n_threads` del pipeline; concurrency limitada (`_get_clip_processing_concurrency`).

### 4.5 Problemas ya detectados (documentados, no ocultados)

1. Bundle de escritorio x64 solo: la app Android no puede ejecutar el binario embebido.
2. Dependencia de `redis` opcional (estado distribuido) y de `filelock` para lock por tarea.
3. Modelos locales pesados (Whisper ~3 GB) descargables; fonts ~142 MB y songs ~56 MB (el propio README advierte que algunas canciones incluidas pueden infringir derechos).
4. `MoviePy` con `TextClip`/Pillow: la generación de subtítulos por texto rasterizado (Pillow) es costosa en dispositivo móvil y requiere manejo de fuentes/ shaping.
5. `khatt` (HarfBuzz+FreeType) solo para subtítulos con escritura compleja; no existe equivalente Android listo sin trabajo.

---

## 5. Dependencias compatibles e incompatibles con Android

| Dependencia original | Tipo | ¿Android? | Equivalente propuesto |
|---|---|---|---|
| Python 3.11 runtime | runtime | ❌ NO | Kotlin nativo + opcional Rust/JNI |
| `streamlit` / `starlette` / `uvicorn` / `fastapi` | servidor/UI Web | ❌ NO | Compose UI + capa de servicios Kotlin (lógica reutilizable); sin servidor local |
| `moviepy` 2.2.1 + `ffmpeg`/`ffprobe` (imageio-ffmpeg) | pipeline vídeo | ❌ NO (pero lógica reutilizable) | Media3 Transformer / Media3 Effect / ExoPlayer concat en preview; **FFmpegKit** (LGPL) o MediaCodec en exportación |
| `pydub` + `audioop-lts` + `pyloudnorm`-like volúmenes | audio | ❌ NO | Media3 `AudioProcessor` (ChannelMixingAudioProcessor), PCM/AAC vía MediaCodec |
| `faster-whisper` + `ctranslate2` + `av` | STT local | ❌ NO | **Whisper.cpp** vía Rust/JNI con modelos cuantizados descargables, o proveedor de transcripción remota |
| `edge-tts` | TTS cloud (WebSocket) | ❌ NO | Android `TextToSpeech` (offline/installed) + proveedores TTS REST/SSE vía Ktor |
| `azure-cognitiveservices-speech`, `minimax_tts`, `elevenlabs`, `siliconflow`, `gemini_tts`, `mimo_tts`, `chatterbox`, `kokoro`, `fish_audio`, `voxcpm` | TTS cloud | ⚠️ API REST/SSE | **SÍ en principio**: implementar abstracción `TtsProvider` con HTTP (Ktor OkHttp + SSE parsing); la SDK de Azure no está en Android pero su API REST sí |
| `openai`, `google-genai`, `dashscope`, `litellm`, `azure`, `minimax`, `elevenlabs`, `groq`, `ollama`, gateways | LLM | ⚠️ API | **SÍ**: mismo patrón HTTP; Ktor client |
| `numpy`, `pandas`, `Pillow`, `Pillow>=13` (override) | datos/imágenes | ❌ NO | Kotlin arrays/Bitmap/ImageDecoder/Coil; shaping con texto |
| `khatt[video]` (HarfBuzz+FreeType) | shaping RTL | ❌ NO | HarfBuzz vía Rust (`harfbuzz-rs`) o shaping nativo Android Text/Canvas |
| `redis` | estado | ❌ NO (opcional) | Room + DataStore + in-memory StateFlow |
| `filelock`, `tenacity`, `loguru`, `tqdm`, `pyyaml`, `toml`, `requests`, `httpx` | infra | ⚠️ parcial | Kotlin stdlib + Ktor Logging/OkHttp + Room/DataStore |

**Compatibles (reutilizar lógica, no librería):** todos los proveedores LLM/TTS que exponen REST/WebSocket pueden servirse con un cliente HTTP Android nativo (Ktor/OkHttp); los algoritmos (prompts, validación, shaping, alineación, fallback de codec) se portan como código Kotlin puro.

### 5. Tabla de equivalencias tecnologías originales ↔ Android

| Área original | En el original | Equivalente Android | Estado |
|---|---|---|---|
| UI | Streamlit + `webui/Main.py` + CSS/Tk | Jetpack Compose + Material3 | ❌ NO → reimplementar; **no** WebView/WebView de Streamlit |
| Server | FastAPI + Uvicorn + Streamlit App | Capa de dominio Kotlin + WorkManager | ⚠️ logica reutilizable |
| Render | MoviePy clips → ffmpeg concat | Media3 Transformer (EditedMediaItem/Crop/Presentation/Overlay/AudioProcessor/ConcatenatingMediaSource) + FFmpegKit | ⚠️ parcial (ver riesgos) |
| ffmpeg CLI filters | `-f concat`, `-c:v libx264 -vf BT.709 -pix_fmt yuv420p -t` | Media3 Effects `Presentation`/`Crop`/`OverlayEffect`; FFmpegKit para lo no cubierto | ⚠️ parcial |
| Texto/subtítulos | Pillow `TextClip` (rasterización + wrap + stroke) | OverlayEffect (texto) / sprites PNG animados / Compose Canvas | ✅ viable con Media3 `OverlayEffect` (text) y previews Compose |
| Audio | pydub/AudioFileClip/BGM mix | Media3 `AudioProcessor`s (ChannelMixing) + MediaCodec/AAC | ⚠️ viable |
| STT | faster-whisper/CTranslate2 | Whisper.cpp (Rust) | ❌→ ⚠️ |
| TTS | edge-tts/otros (SubMaker) | Android TTS + proveedores HTTP | ✅ viable |
| Imagen material | Pillow/PixiPy decode + motion zoom | ExoPlayer/ImageItem + `ScaleAndRotateTransformation` | ⚠️ |
| Almacenamiento | disco local + `desktop_storage.py` | Room + DataStore + SAF + cache dir | ✅ |
| Estado tareas | Memory/Redis + file lock | Room + WorkManager + ForegroundService + locks | ✅ |
| Construcción | Docker/uv/pip/requirements | Gradle + Kotlin + Maven/Gradle deps | ✅ |

---

## 6. Arquitectura Kotlin/Rust propuesta (módulos)

Estructura propuesta (mismo orden de los módulos solicitados):

```
mpt-android/
├── settings.gradle.kts / build.gradle.kts / version catalog
├── app/            # Compose, DI (Hilt/Koin), Activities, WorkManager wiring
├── core/           # VideoParams, TaskState, errores, utils, cancel tokens
├── ai/             # LlmProvider, ImageProvider, VideoProvider, TtsProvider, auth
├── script/         # prompts, JSON parsing, segmentación, términos
├── media/          # buscadores, descargas streaming, cache LRU, SAF, probe
├── audio/          # TTS providers, duración, BGM, mezcla
├── subtitles/      # formatos, alineación, estilos, shaping, render animación
├── rendering/      # Media3 Transformer backend, FFmpegKit fallback, Jobs
├── storage/        # Room, DataStore, Keystore, SAF export/import, temp dirs
└── native/         # Rust opcional (módulo de cómputo puro, p.ej. shaping/timing)
```

Reglas de dependencias:
- `app` → todos (solo a nivel de composición).
- `core` → sin módulos de dominio.
- `ai` → `core` únicamente.
- `script, media, audio, subtitles` → `core`.
- `rendering` → `core`, `media`, `audio`, `subtitles`.
- `storage` → `core`.
- `native` → hoja; solo consumido por módulos que demuestren necesidad.

Decisión de fases preliminares: el primer entregable funcional nativo será *generar guion con LLM → audio TTS → subtítulos → render MP4 (vertical)*, con WorkManager + ForegroundService.

---

## 7. Riesgos técnicos

1. **Exportación**: Media3 Transformer soporta 1 secuencia mixta video+audio y 1 secuencia de audio (hasta 2 secuencias), con efectos built-in (`Presentation`, `ScaleAndRotateTransformation`, `Crop`, `OverlayEffect`, `AudioProcessor`/mixing). **No cubre todas las composiciones arbitrarias** del original (transiciones complejas, concat arbitrario de >2 secuencias). FFmpegKit (LGPL, sin x264/x265/vid.stab; con fork mantenido para SDK 35 y 16 KB page) es el fallback natural para el paso de concat/encode.
2. **RAM**: original carga clips completos; Android debe operar por archivos/capas (Media3) y con un único render activo; presupuesto (p.ej. 512 MB) y streaming.
3. **TTS**: Edge TTS (WebSocket) no portable; Azure Speech SDK no en Android (usa REST); `Android TextToSpeech` depende del motor instalado.
4. **Whisper**: faster-whisper no portable → Whisper.cpp con modelos cuantizados o remoto.
5. **Shaping**: `khatt`/HarfBuzz+FreeType → harfbuzz-rs o shaping nativo.
6. **Fondos/servicios**: WorkManager + ForegroundService para render/export; restricciones Android 12+.
7. **Claves/OAuth**: sin WebView embebido; OAuth vía Custom Tabs; secretos en Keystore/EncryptedSharedPreferences; nunca en APK/logs.
8. **Recursos**: fuentes ~142 MB y songs ~56 MB intransmisibles; copyright de música incluida.
9. **Nativos**: 16 KB page size (forks mantenidos FFmpegKit ya lo soportan); sin C/C++ escrito a mano (FFmpegKit como dependencia).
10. **Licencias**: MIT del proyecto exige conservar avisos; FFmpegKit LGPL (sin GPL); `-gpl` variant introduces GPL al producto completo.

---

## 8. Plan de adaptación por fases

| Fase | Contenido | Criterio de salida |
|---|---|---|
| 0 | Auditoría (este documento) | ✔ informe entregado, sin código de producción |
| 1 | Scaffold multi-módulo + `core` + `storage` + UI Compose real | App arranca, CRUD proyecto local |
| 2 | `ai` + `script` | Generación de guion real con proveedor configurado por el usuario |
| 3 | `audio` + `subtitles` + `bgm` | TTS real, SRT/VTT, subtítulos sincronizados, BGM |
| 4 | `media` | Búsqueda/descarga/caché/SAF real |
| 5 | `rendering` MVP | Export MP4 real (portrait/landscape), progreso, cancelación, sin archivo corrupto |
| 6 | Paridad funcional | Efectos, transiciones, animaciones, 1:1, proveedores restantes |
| 7 | Estabilidad/licencias/QA | Pruebas, auditoría de permisos/licencias, rendimiento |

---

## 9. Estimación de dificultad por módulo

| Módulo | Dificultad | Justificación |
|---|---|---|
| `app` (UI Compose) | M | Muchas pantallas; patrón estándar |
| `core` | S | Modelos/errores/utils, alto valor unitario |
| `ai` | L | Múltiples providers, OAuth sin WebView, secrets |
| `script` | M | Lógica pura + prompts |
| `media` | L | APIs, descargas, caché, SAF |
| `audio` | XL | TTS multi-provider, duraciones, mezcla |
| `subtitles` | L–XL | Timings, estilos, shaping RTL |
| `rendering` | XL | Mayor riesgo técnico |
| `storage` | M | Room/DataStore/Keystore/SAF maduros |
| `native` (Rust) | M | Solo si se justifica mediblemente |

---

## 10. Restricciones y estado actual de la fase

- **No se ha reescrito nada** todavía: no hay proyecto Gradle/Kotlin/Android generado en esta fase; este documento es el deliverable.
- El entregable pendiente para cerrar la fase 1 son las secciones de detalle ya escritas en el repositorio (`docs/FASE1_AUDITORIA.md` de este workspace).
- Siguientes pasos solo cuando el usuario lo autorice: scaffold del proyecto Android + módulo `app`.
