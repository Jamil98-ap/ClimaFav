# ClimaFav 🌦️

App Android individual para el Proyecto Final de **Aplicaciones Móviles**. Muestra el clima
actual de la ubicación (GPS) y permite guardar ciudades favoritas para consultar su clima
en cualquier momento.


## 1. Descripción de la app

- **Inicio**: muestra el clima de tu ubicación actual (GPS) y la lista de tus ciudades favoritas,
  cada una con su temperatura actual.
- **Buscar**: busca cualquier ciudad del mundo (API de geocodificación) y agrégala a favoritos.
- **Detalle**: temperatura, sensación térmica, humedad, viento y descripción del clima de una
  ciudad favorita, en la unidad (°C/°F) que elijas en Ajustes.
- **Ajustes**: modo oscuro y unidad de temperatura, persistidos con DataStore.

## 2. Capturas de pantalla

| Inicio (favoritos) | Buscar ciudad | Detalle de una ciudad |
|---|---|---|
| ![Inicio](screenshots/home.png) | ![Buscar](screenshots/search.png) | ![Detalle](screenshots/detail.png) |

| Permiso de ubicación en tiempo de ejecución | Ajustes |
|---|---|
| ![Permiso de ubicación](screenshots/permisos_ubicacion.png) | ![Ajustes](screenshots/settings.png) |

## 3. Arquitectura elegida

**MVVM + Repository (Clean Architecture)**, en 3 capas:

- **UI** (`ui/screens`, `ui/viewmodel`): Jetpack Compose + Navigation + StateFlow. El ViewModel
  nunca llama directamente a Retrofit ni a los DAOs.
- **Repository** (`data/repository`): combina las dos fuentes de datos y expone una única
  interfaz (`WeatherRepository`) al ViewModel.
- **Data** (`data/local`, `data/remote`, `data/preferences`): Room (favoritos), Retrofit
  (clima + búsqueda) y DataStore (ajustes de usuario).

Ver diagrama completo en [`ARCHITECTURE.md`](./ARCHITECTURE.md).

## 4. API utilizada

**[Open-Meteo](https://open-meteo.com/)** — API REST gratuita, sin necesidad de API key:

- `https://api.open-meteo.com/v1/forecast` → clima actual (temperatura, sensación térmica,
  humedad, viento, código de clima).
- `https://geocoding-api.open-meteo.com/v1/search` → búsqueda de ciudades por nombre.

También se usa `https://flagcdn.com` (gratuito, sin key) con **Coil** para cargar la bandera
de cada país en las listas de ciudades.

## 5. Requisitos técnicos cubiertos

| Requisito | Dónde está |
|---|---|
| 3+ pantallas navegables | `Home`, `Search`, `Settings`, `Detail` (`ui/navigation/Screen.kt`) |
| LazyColumn | `HomeScreen.kt`, `SearchScreen.kt` |
| Imágenes desde internet (Coil) | Banderas de países en `HomeScreen.kt` / `SearchScreen.kt` |
| MVVM + Repository | `ui/viewmodel/*`, `data/repository/*` |
| Corrutinas + StateFlow | `viewModelScope.launch`, `StateFlow` en ambos ViewModel |
| Room | `data/local/*` (ciudades favoritas) |
| DataStore | `data/preferences/UserPreferencesRepository.kt` (modo oscuro, unidad de temperatura) |
| Retrofit + estados carga/éxito/error | `UiState<T>` sellada, usada en toda la UI |
| GPS + permisos en tiempo de ejecución | `location/LocationHelper.kt` + manejo de permisos en `MainActivity.kt` |
| Rechazo de permisos manejado | `HomeScreen.kt` muestra botón para reintentar si el permiso fue negado |

## 6. Cómo abrir el proyecto

1. Abre Android Studio (Koala o superior) → **Open** → selecciona la carpeta `ClimaFav/`.
2. Deja que Gradle sincronice (descargará las dependencias de `gradle/libs.versions.toml`).
3. Ejecuta en un emulador o dispositivo con **Android 8.0 (API 26) o superior**, con Google Play
   Services (para el GPS) e internet.
4. Al abrir la app por primera vez, acepta el permiso de ubicación para ver el clima de "Mi ubicación".


## 7. Estructura del proyecto

```
ClimaFav/
├── app/src/main/java/com/example/climafav/
│   ├── data/
│   │   ├── local/         Room (CityEntity, CityDao, WeatherDatabase)
│   │   ├── remote/        Retrofit (ForecastApi, GeocodingApi, DTOs)
│   │   ├── preferences/   DataStore (UserPreferencesRepository)
│   │   └── repository/    WeatherRepository (interfaz + implementación)
│   ├── domain/model/      City, WeatherInfo, UiState (modelos de dominio)
│   ├── location/          LocationHelper (GPS)
│   ├── ui/
│   │   ├── navigation/    Rutas (Screen.kt)
│   │   ├── screens/       Home, Search, Detail, Settings (Compose)
│   │   ├── theme/         Material3 (Color, Type, Theme)
│   │   └── viewmodel/     WeatherViewModel, SettingsViewModel
│   ├── ClimaFavApplication.kt   (contenedor de dependencias manual)
│   └── MainActivity.kt          (NavHost + permisos de ubicación)
└── app/src/main/AndroidManifest.xml
```

