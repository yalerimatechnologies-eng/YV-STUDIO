# Architecture

Single Gradle module `:app` for v0.1, organised by package so it can be split into modules later:

- `data`: Room database, repository, Clip model (projects stored locally).
- `media`: metadata and thumbnails (MediaMetadataRetriever).
- `export`: Media3 Transformer export, saved to Movies/YVStudio via MediaStore.
- `ui`: Compose theme, components, screens and navigation.

## Decisions

- minSdk 29: MediaStore saving without storage permission.
- No Hilt yet: manual wiring in `YVApp` is enough for v0.1; revisit when modules are split.
- Video import uses the system file picker (SAF) with persisted read access; media is never copied or uploaded.
- Backend (Supabase), Google sign-in and Play Billing are intentionally absent until credentials and consoles are set up.
