# Shelf

Android demo app for a technical interview: an offline-first retail catalog built with Jetpack Compose and the published [MNS Design System](https://github.com/matheusbrum11/mns-design-system) (`io.github.matheusbrum11:mns-design-system:0.1.0`).

## Run

```bash
./gradlew installDebug
./gradlew testDebugUnitTest
```

Everything runs offline. The REST API is served by `LocalApiInterceptor`, which answers `GET v1/products` from `app/src/main/assets/api/v1/products.json`. To use a real backend, host that JSON anywhere, set `API_BASE_URL` and `USE_LOCAL_API = false` in `app/build.gradle.kts`.

## Architecture

```
app
├── domain        models, repository contracts, use cases (pure Kotlin)
├── data
│   ├── remote    Retrofit API, DTOs, local API interceptor
│   ├── local     Room database (products + favorites)
│   ├── preferences  DataStore settings
│   └── repository   offline-first repository + mappers
├── di            Hilt modules
└── ui            MVVM screens (StateFlow UI state + one-shot events)
core/designsystem  Shelf layer on top of MNS Design System
```

- **Offline-first**: Room is the single source of truth. The UI observes Room through `Flow`; `refresh()` fetches the API and upserts. Favorites live in their own table, so a sync never wipes them.
- **Error handling**: network, HTTP and parsing failures map to `AppError`. Without cache you see a full error state with retry; with cache you see an offline banner plus a snackbar.
- **Product registration**: a validated form (`ValidateProductDraftUseCase`) with live preview creates products that only exist on the device. They are flagged `isLocal`, so a sync never removes them.
- **Stock control**: stock changes are stored in a `stock_movements` ledger. Effective stock = server stock + sum of movements, computed in SQL, so adjustments survive every sync and the detail screen shows the history. The DAO applies each movement in a transaction and refuses negative stock.
- **Database migration**: Room v1 → v2 (`MIGRATION_1_2`) adds the new column and table without losing cached data, covered by `ShelfDatabaseMigrationTest`.
- **Settings → Simulate offline** makes every request fail, which shows those flows live.
- **Security / performance**: cleartext traffic blocked, backups excluded, R8 + resource shrinking on release, stable keys and `animateItem` in lazy lists, `WhileSubscribed` state sharing.

## Design system module

`core:designsystem` exposes the MNS library (`api`) and adds motion components inspired by React Bits, ported to Compose:

| Component | Inspiration | Used in |
|---|---|---|
| `AuroraBackground` | Aurora | Catalog header |
| `RevealText` | SplitText | Catalog greeting |
| `ShinyText` | ShinyText | Taglines |
| `CountUpCurrency` | CountUp | Product price |
| `Modifier.sparkBurst` + `FavoriteButton` | ClickSpark | Favorite toggle |
| `Modifier.spotlight` | SpotlightCard | Product cards |
| `Modifier.staggeredEntrance` | AnimatedList | Lists and detail sections |
| `Modifier.bounceClick` | — | Cards and buttons |
| `Modifier.shake` | — | Invalid form submit |
| `ShelfStateSwitcher` | — | Loading / error / content transitions |

Navigation uses type-safe routes with shared element transitions (card → detail).

## Tests

- `FilterCatalogUseCaseTest`: pure domain logic
- `CatalogViewModelTest`: UI state machine with a fake repository, Turbine and coroutines-test
- `ValidateProductDraftUseCaseTest`: form rules
- `ProductFormViewModelTest`: validation flow and save event
- `OfflineFirstProductRepositoryTest`: integration test with Robolectric, in-memory Room and MockWebServer (sync, errors, stock ledger, local products)
- `ShelfDatabaseMigrationTest`: opens a real v1 database with the v2 schema
