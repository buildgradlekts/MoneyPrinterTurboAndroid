# MoneyPrinterTurbo Android — Fase 2

Adaptación nativa Android de **MoneyPrinterTurbo** (v1.3.12) hacia una aplicación Android con **Kotlin**, **Jetpack Compose** y **Material 3**.

> Fase 2 de la transformación: **arquitectura nativa, primera interfaz funcional y sistema de proyectos real (Room + DataStore)**.
> El documento obligatorio de la fase anterior se conserva en `docs/FASE1_AUDITORIA.md`.

## Estado actual

Esta fase entrega un **proyecto Android real, compilable a nivel de fuente, funcional en su primera superficie**:

- Módulos nativos independientes (`app`, `core`, `ai`, `script`, `media`, `audio`, `subtitles`, `rendering`, `storage`).
- Interfaz Compose con pantallas: **lista de proyectos**, **crear proyecto**, **detalle/eliminar proyecto**, **ajustes**.
- Estados de UI: **carga, error, vacío y éxito**.
- Persistencia real de proyectos con **Room** (tablas `projects`, columnas `name`, `created_at`, `config_json`).
- Preferencias persistentes con **DataStore** (tema oscuro).
- Validación real de nombre de proyecto (`core.ProjectName`, máximo 60 caracteres).

Lo que **NO** incluye esta fase (se desarrollará en fases posteriores):

- Generación de guiones con LLM.
- Síntesis de voz (TTS).
- Subtítulos.
- Materiales.
- Renderizado/exportación MP4.
- Publicación social.

## Stack tecnológico

| Elemento | Valor |
|---|---|
| Kotlin | 2.0.21 |
| AGP | 8.7.3 |
| Compose BOM | 2024.09.03 |
| Material 3 | 1.3.0 |
| Lifecycle | 2.8.7 |
| Room | 2.6.1 |
| DataStore | 1.1.1 |
| Min SDK | 24 |
| Compile/Target SDK | 34 |
| JDK | 17 |

## Compilación (en máquina con JDK 17 + Android SDK)

```bash
./gradlew :app:assembleDebug
./gradlew :core:test
```

## Módulos

| Módulo | Responsabilidad en Fase 2 |
|---|---|
| `:app` | UI Compose (pantallas), `MptApplication`, `MainActivity`, ViewModels, tema. |
| `:core` | Errores (`MptError`), `CancelToken`, `ProjectName`, pruebas unitarias. |
| `:ai` | Contrato `LlmProvider` (`LlmRequest`, `LlmGeneration`, `LlmUiState`). |
| `:script` | Dominio `Script`. |
| `:media` | Dominio `MediaSource` / `MediaAsset`. |
| `:audio` | Dominio `TtsRequest`, `TtsResult`, `TtsProvider`. |
| `:subtitles` | Dominio `SubtitleCue`, `SubtitleStyle`. |
| `:rendering` | Dominio `RenderRequest`, `RenderProgress`, `RenderJob`. |
| `:storage` | Entidad/DAO/DB Room, repositorio, preferencias DataStore. |

## Fases siguientes

La Fase 3 comenzará con el módulo `:ai` + `:script` (generación de guion real con proveedor configurado por el usuario).

## Licencias

- Proyecto original: MIT (Copyright (c) 2024 Harry) — ver `docs/FASE1_AUDITORIA.md`.
- Dependencias nativas: sin FFmpegKit/Rust en esta fase; se incorporarán cuando el pipeline de render lo requiera.
