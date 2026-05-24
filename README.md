# Reto Rick & Morty — wvera

App Android que consume la [Rick & Morty API](https://rickandmortyapi.com/) y muestra el listado de personajes con su detalle y los episodios en los que aparece. Hecha como prueba técnica para Arkano.

## Cómo correrla

Abrir el proyecto en Android Studio (necesita una versión que soporte AGP 9.2 / Kotlin 2.2) y darle a Run. 
La app sólo pide permiso de internet; no hay variables de entorno, keystores ni build flavors. 
Min SDK 24, target SDK 36.

```
./gradlew :app:installDebug
```

## Stack usado para la prueba 

- **Kotlin + Jetpack Compose** con Material 3 (BOM `2026.02.01`).
- **Retrofit + OkHttp + kotlinx.serialization** para la red. Elegí kotlinx.serialization sobre Moshi/Gson porque se lleva mejor con `data class` puras y `@SerialName`, y no requiere reflection ni KAPT.
- **Coil** para imágenes / tiene lo necesario para la prueba si usaramos gif o manejo mas complejo posiblemente se usara otra.
- **Navigation Compose 2.8** con rutas type-safe (`@Serializable object` / `data class`). Sin strings con placeholders.
- **ViewModel + StateFlow + sealed UiState** en cada pantalla.
- DI manual con un `object NetworkModule` y `ViewModelFactory` por pantalla. A esta escala Hilt seria un sobreesfuerzo innecesario.

## Asistentes de IA en el desarrollo

En la actualidad uso IA como parte de mi flujo diario, y para esta prueba no fue distinto. Lo dejo explícito porque hoy es información relevante al evaluar una entrega.

- **Claude (Anthropic)**: pair de discusión técnica, validación de versiones recientes (AGP 9.2, Compose BOM, Navigation type-safe).
- **Stitch (Google AI)**: primera propuesta de paleta dark inspirada en R&M, ajustada después a los slots de Material 3.
- **Agent Android Studio**: usado para estructurar de buena forma los commits realizados. 

Cada sugerencia entró al código sólo después de revisarla y entenderla. La arquitectura, separación de capas, paginación con `snapshotFlow` y branching del `Repository` los decidí y escribí yo. Si surge alguna duda sobre una decisión específica durante la revisión, puedo explicarla.

## Estructura

```
app/src/main/java/com/grupopulpo/challengearcana/
├── data/
│   ├── model/        # DTOs serializables (Character, Episode, LocationRef…)
│   ├── remote/       # API + NetworkModule
│   └── repository/   # CharactersRepository
└── ui/
    ├── characters/   # Lista + ViewModel + UiState
    ├── detail/       # Detalle + ViewModel + UiState
    ├── common/       # ChipStatus + datos de @Preview
    ├── navigation/   # AppNavigation con rutas type-safe
    └── theme/        # Paleta dark inspirada en R&M
```

## Decisiones que vale la pena explicar

**Paginación manual con `snapshotFlow`.** Pude haber metido Paging 3, pero era una dependencia pesada para un endpoint ya paginado de forma simple. Observo `LazyListState` y disparo `loadNextPage()` cuando el usuario está a 3 ítems del final. `distinctUntilChanged + filter` evitan que se encadenen cargas tras anexar cada página.

**Error de paginación con retry explícito.** Si la siguiente página falla no oculto el problema en silencio: muestro un footer "No se pudieron cargar más" con un botón de reintentar, y bloqueo el auto-load hasta que el usuario actúe. Sin eso, el `snapshotFlow` volvería a disparar y la app fallaría en cada tick del scroll.

**El repositorio resuelve la rareza de la API de episodios.** R&M devuelve un objeto único en `/episode/{id}` y una lista en `/episode/{id1},{id2}`. Lo manejé en `CharactersRepository.getEpisodesFromUrls` con un branching por cantidad, en vez de filtrar esto en la UI o el ViewModel.

**Logging por buildType.** `HttpLoggingInterceptor` en `BODY` para debug y `NONE` para release usando `BuildConfig.DEBUG`. Activé `buildConfig = true` en `buildFeatures` para tener acceso.

**Tema dark-only con paleta R&M.** Verde portal, azul Rick, fondos espaciales. Material default con morado se sentía fuera de tono con el universo de la serie. La paleta inicial la sugirió Stitch (la IA de UI de Google) y la ajusté para los slots de Material 3.

**Sin caché local (Room).** Para una prueba técnica es overkill. Dado que coil cachea imágenes en disco por defecto, que es lo que más pesa visualmente.

## Qué dejé fuera y qué haría con más tiempo

Para no inflar el alcance dejé varias cosas en el tintero. Las pongo aquí porque sé que se notan al revisar el código:

- **Búsqueda + filtros por estado.** Lo natural sería server-side usando los query params de la API (`?name=`, `?status=`), implementado en el ViewModel y reset de paginación al cambiar filtros. Lo dejé como alcance porque crearlo a último momento se habría notado.
- **Tests unitarios.** El branching de `getEpisodesFromUrls` y los happy/error paths de los ViewModels son los candidatos para esto. Un `FakeRickAndMortyApi` (interface ya está) + `kotlinx-coroutines-test`. El código está armado para que sean fáciles de añadir.
- **`BASE_URL` como campo de `BuildConfig`** para poder cambiar entre staging y prod sin tocar código.
- **Detección de IOException** para mostrar "Sin conexión" en vez del mensaje genérico de error.
- **i18n con `strings.xml`.** Ahora los textos los deje en español y están inline. En una app real irían a recursos para soportar otros idiomas.
- **Mejoras visuales**: posiblemente algunos como por ejemplo efecto en el status cuando "Alive" asi diferenciamos el estado mas palpablemente.

## Notas sobre el código

- Los `@Preview` viven en `main` y comparten datos sintéticos en `ui/common/PreviewSamples.kt`. En una codebase de producción los movería a `src/debug/` para no incluirlos en el APK de release.
- El status que devuelve la API (`alive` / `dead` / `unknown`) se mapea a etiquetas en español en `ChipStatus.statusLabel`. Otros campos libres (species, gender, type, ubicaciones, nombres de episodios) quedan como vienen porque la API no garantiza un set cerrado.
- El título "Reto Rick & Morty — wvera" en el `TopAppBar` lleva mi tag para identificar la entrega.
- Para

