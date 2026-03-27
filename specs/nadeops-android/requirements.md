# Requirements Document

## Introduction

NadeOps es una app Android nativa offline-only orientada a consulta táctica de utilidades de CS2 con acceso en 1 o 2 toques. El producto prioriza velocidad de acceso, organización local del contenido y una UX compacta para uso práctico entre rounds o durante estudio.

## Design Specification

1. Purpose Statement: NadeOps debe sentirse como una libreta táctica de bolsillo, no como una red social ni como un catálogo genérico de media. La interfaz tiene que reducir fricción cognitiva: mapa, lado, categoría, utilidad y media deben estar disponibles con navegación corta y lectura inmediata.
2. Aesthetic Direction: Industrial/utilitarian.
3. Color Palette:
   - `#0B0F14`
   - `#161C24`
   - `#F4B942`
   - `#D8E0EA`
   - `#58C4B0`
4. Typography:
   - `Space Grotesk`
   - `IBM Plex Mono`
5. Layout Strategy: headers anchos con bloques tácticos, cards compactas de bordes duros, chips densos para metadata y una jerarquía visual que privilegia listas rápidas antes que hero sections decorativas.

## Requirements

### Requirement 1 - Offline Tactical Catalog

**User Story:** Como jugador de CS2, quiero consultar utilidades sin conectividad ni backend para depender solo del contenido local de mi dispositivo.

#### Acceptance Criteria

1. While the app is installed on the device, when the user opens NadeOps sin internet, the system shall permitir navegar mapas, listas, detalles, favoritos, práctica y recientes usando solo datos locales.
2. When the app starts, the system shall no realizar llamadas a APIs externas, autenticación, sync en la nube ni dependencias remotas de contenido.
3. When the user consulta una utilidad, the system shall cargar imágenes y videos únicamente desde assets locales o persistencia local.

### Requirement 2 - Idempotent Local Seed

**User Story:** Como editor del contenido, quiero sembrar la base local desde JSON en assets para mantener el catálogo controlado manualmente.

#### Acceptance Criteria

1. When the app performs the initial bootstrap, the system shall parse local JSON assets and persist maps, utilities, media, tags y execute packs en Room.
2. While the same seed version is already applied, when the app restarts, the system shall evitar duplicados y no reinsertar contenido innecesariamente.
3. When the user triggers a reset, the system shall borrar la base local y volver a sembrarla desde assets en forma consistente.
4. When a JSON item has unknown or malformed optional fields, the system shall tolerate the input when possible and skip only invalid records instead of aborting the whole import.

### Requirement 3 - Fast Browse Flow

**User Story:** Como usuario, quiero llegar desde Home hasta una utilidad en uno o dos toques para consultar setups bajo presión.

#### Acceptance Criteria

1. When the user opens Home, the system shall mostrar mapas, accesos rápidos, instants, executes, favoritos, práctica y recientes.
2. When the user selects a map, the system shall mostrar el selector T / CT / General y categorías tácticas relevantes para ese mapa.
3. When the user selects a category or quick section, the system shall abrir una lista filtrada sin requerir pasos intermedios innecesarios.

### Requirement 4 - Local Search And Filters

**User Story:** Como usuario, quiero búsqueda local instantánea y filtros combinables para encontrar una utilidad específica rápidamente.

#### Acceptance Criteria

1. While the user types in the list search field, when the query changes, the system shall actualizar la lista localmente sin backend.
2. When the user applies filters by side, type, target, context, technique or difficulty, the system shall combinar esos filtros sobre el catálogo local.
3. When the user defines sort mode and default filters, the system shall persist those preferences locally and reapply them on future sessions.

### Requirement 5 - Utility Detail Learning View

**User Story:** Como usuario, quiero una vista de detalle clara con media, metadata y notas para aprender cada lineup.

#### Acceptance Criteria

1. When the user opens a utility detail, the system shall mostrar título, metadata, tags, pasos descriptivos, media local y estado de favorito.
2. When local video media exists, the system shall reproducirlo mediante Media3/ExoPlayer respetando preferencias de autoplay y mute.
3. When the user edits a personal note, the system shall persist it locally and restore it in later sessions.
4. When the user changes the learning status, the system shall persist the new state locally.

### Requirement 6 - Favorites Practice And Recents

**User Story:** Como usuario, quiero separar utilidades favoritas, en práctica y recientes para entrenar más rápido.

#### Acceptance Criteria

1. When the user marks or unmarks a favorite, the system shall update the favorite state locally and reflect it across all screens.
2. When the user opens a utility detail, the system shall register the utility in recent views with timestamp ordering.
3. When the user browses Practice, the system shall group utilities by `pending`, `practicing` and `mastered`.

### Requirement 7 - Tactical Execute Packs

**User Story:** Como IGL o jugador, quiero consultar execute packs ordenados para revisar secuencias tácticas por mapa y lado.

#### Acceptance Criteria

1. When execute pack data is present in local content, the system shall expose execute packs on Home and map-specific flows.
2. When the user opens an execute pack, the system shall display the ordered utilities that compose that plan.

### Requirement 8 - Tactical Visual Identity

**User Story:** Como usuario, quiero una interfaz oscura, táctica y compacta que priorice legibilidad en contexto competitivo.

#### Acceptance Criteria

1. When the app renders on phone form factors, the system shall use a dark theme by default with a compact layout and clear contrast.
2. When metadata is displayed, the system shall use chips and compact information bands instead of oversized decorative components.
3. While the user scrolls dense lists, the system shall keep cards compact and scannable.

### Requirement 9 - Performance And Build Quality

**User Story:** Como desarrollador, quiero una base mantenible y optimizada para que la app compile, escrole fluido y sea fácil de extender.

#### Acceptance Criteria

1. When the app loads content, the system shall move parsing, database work and filtering off the main thread.
2. When the app composes lists, the system shall use lazy containers and stable UI state to avoid unnecessary recompositions.
3. When the app is prepared for release, the system shall include baseline profile support and a technical README.

