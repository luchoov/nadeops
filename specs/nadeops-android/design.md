# Technical Design

## Overview

NadeOps se implementa como un monolito limpio con dos módulos Gradle:

- `:app`: aplicación productiva.
- `:baselineprofile`: módulo de generación de perfiles de rendimiento.

Esta decisión mantiene baja la fricción inicial y evita una modularización artificial para un producto 100% offline con un dominio acotado.

## Architecture

```mermaid
flowchart LR
    A["JSON assets + media assets"] --> B["AssetSeedManager"]
    B --> C["Room"]
    D["Proto DataStore"] --> E["SettingsRepository"]
    C --> F["ContentRepository"]
    F --> G["ViewModels + StateFlow"]
    E --> G
    G --> H["Jetpack Compose UI"]
```

### Layering

- `core`: theme, navigation, shared UI helpers, asset helpers.
- `data`: Room, DAO, entities, seed manager, DataStore, repository implementations.
- `domain`: enums y modelos de UI/negocio livianos.
- `ui`: pantallas, componentes y ViewModels.

### State Management

- UDF simple por pantalla.
- `ViewModel + StateFlow`.
- Escrituras mediante repositorios.
- Derivación de filtros y agrupaciones principalmente en ViewModels para mantener el SQL simple y la solución extensible.

## Technical Decisions

### 1. Monolito limpio en vez de multi-módulo de features

Justificación:

- reduce complejidad de build y navegación;
- simplifica el seed y el acceso compartido a Room/DataStore;
- sigue separando responsabilidades por paquete sin sobreingeniería.

### 2. Room como fuente única de verdad

Justificación:

- soporta consultas reactivas con `Flow`;
- mantiene el contenido local persistente entre sesiones;
- es suficiente para un catálogo táctico offline y permite reset controlado.

### 3. Seed desde JSON en assets con preservación de estado del usuario

Justificación:

- el contenido editorial vive en assets, alineado con el proceso manual del usuario;
- el seed es idempotente;
- el reseed normal preserva favoritos y progreso de aprendizaje cuando los IDs se mantienen estables.

### 4. Proto DataStore para settings

Justificación:

- settings tipados y evolutivos;
- bajo costo de mantenimiento;
- ideal para tema, autoplay, mute, sort y filtros por defecto.

### 5. Filtros en memoria sobre catálogo reactivo

Justificación:

- el dataset esperado es humano-curado, no masivo;
- evita SQL dinámico complejo;
- habilita búsqueda y filtros instantáneos sin sacrificar claridad.

### 6. Media3 con `asset:///`

Justificación:

- permite reproducir video local sin backend;
- usa la solución estándar moderna del stack Android;
- respeta preferencias de autoplay/mute.

## Data Model

### Content tables

- `MapEntity`
- `UtilityEntity`
- `UtilityMediaEntity`
- `UtilityTagCrossRef`
- `ExecutePackEntity`
- `ExecutePackItemEntity`
- `SeedStateEntity`

### User-state tables

- `PersonalNoteEntity`
- `RecentViewEntity`

### Notes

- `UtilityEntity` mantiene `isFavorite` y `learningStatus` porque son propiedades de consulta frecuente dentro del catálogo.
- `PersonalNoteEntity` se restringe a una nota por utilidad mediante índice único sobre `utilityId`.

## Seeding Strategy

1. `RootViewModel` dispara `seedIfNeeded()` al iniciar.
2. `AssetSeedManager` lee `maps.json`, `utilities.json` y `execute_packs.json` desde `assets/content`.
3. El parser usa `kotlinx.serialization` con `ignoreUnknownKeys` y coerción de valores.
4. Si la versión del seed ya fue aplicada, el proceso termina.
5. Si hace falta sembrar:
   - se parsea el contenido;
   - se fusionan estados de usuario existentes por `utilityId`;
   - se reemplazan tablas editoriales;
   - se conserva user state compatible.
6. `resetAndReseed()` limpia la base completa y vuelve a importar desde assets.

## Navigation

### Top-level destinations

- Home
- Favorites
- Practice
- Recents
- Settings

### Drill-down destinations

- Map
- Utility List
- Utility Detail
- Execute Pack Detail

## UI Design Translation

- dark theme por defecto;
- jerarquía compacta y táctica;
- headers tipo panel operativo;
- chips densos para metadata;
- tipografía combinando display geométrica y mono utilitaria;
- cards de radio bajo y contraste alto para lectura rápida.

## Performance Strategy

- Room + DataStore en `Dispatchers.IO`.
- `collectAsStateWithLifecycle`.
- `LazyColumn` / `LazyVerticalGrid`.
- imágenes con Coil cacheadas por asset URI.
- video con un solo player por pantalla de detalle.
- módulo de Baseline Profiles para el flujo Home -> Map -> List -> Detail.

## Test / Quality Strategy

- build reproducible con version catalog;
- Room schemas exportados;
- test dependencies básicas para UI y benchmark;
- README técnico con estructura, seed y comandos;
- baseline profile module listo para generar perfiles desde dispositivo/emulador.

