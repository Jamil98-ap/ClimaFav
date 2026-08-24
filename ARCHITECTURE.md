# Arquitectura de ClimaFav

```
┌─────────────────────────────────────────────────────────────┐
│                          UI (Compose)                        │
│   HomeScreen · SearchScreen · DetailScreen · SettingsScreen  │
└───────────────────────────┬───────────────────────────────────┘
                             │ collectAsState() sobre StateFlow
┌───────────────────────────▼───────────────────────────────────┐
│                         ViewModel                             │
│         WeatherViewModel        SettingsViewModel             │
│   (viewModelScope + StateFlow, jamás llama a Retrofit/Room)   │
└───────────────────────────┬───────────────────────────────────┘
                             │ suspend fun / Flow
┌───────────────────────────▼───────────────────────────────────┐
│                    Repository (Clean Architecture)            │
│   WeatherRepository (interfaz) → WeatherRepositoryImpl        │
│           UserPreferencesRepository (DataStore)               │
└─────────┬───────────────────────────────────┬─────────────────┘
          │                                   │
┌─────────▼─────────┐               ┌─────────▼─────────────┐
│   Fuente LOCAL     │               │    Fuente REMOTA       │
│  Room (CityDao)    │               │  Retrofit               │
│  favoritos, ajustes│               │  ForecastApi (clima)    │
│  DataStore         │               │  GeocodingApi (buscar)  │
└────────────────────┘               │  → api.open-meteo.com   │
                                      └──────────────────────────┘
```

**Flujo típico (ver clima de una ciudad favorita):**
UI (`HomeScreen`) → `WeatherViewModel.weatherStateFor(city)` → `WeatherRepository.getWeather()`
→ `ForecastApi` (Retrofit, red) → `WeatherInfo` → `StateFlow<UiState<WeatherInfo>>` → recompone la UI.

**Flujo típico (guardar favorito):**
UI (`SearchScreen`) → `WeatherViewModel.addFavorite(city)` → `WeatherRepository.addFavoriteCity()`
→ `CityDao.insertCity()` (Room) → `Flow` de `getFavoriteCities()` emite la nueva lista → `HomeScreen` se actualiza sola.
