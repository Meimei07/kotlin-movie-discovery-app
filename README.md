# Movie Discovery

**Movie Discovery** is an Android app for browsing movies, exploring cast and crew details, reading reviews, searching titles, and saving favourites to a personal account.

It combines a custom backend for user authentication and favourites with the [TMDB API](https://www.themoviedb.org/documentation/api) for up-to-date movie data.

## Features

- **Discover Movies:** Browse movies, with full-list views and smooth skeleton loading states.
- **Search:** Quickly find movies by title with paginated results.
- **Rich Movie Details:** View overviews, genres, ratings, runtime, release dates, budget, revenue, and trailers.
- **Cast, Crew & Reviews:** Explore dedicated screens for full movie credits and paginated reviews.
- **Personal Account & Favourites:** Register, log in, reset passwords via OTP, save favourite movies, update your display name, change password or delete your account.

## Screenshots
| Register | Login | Forget Password | Verify OTP | Reset Password |
| :---: | :---: | :---: | :---: | :---: |
| <img src="./docs/register.png" width="180" alt="Register" /> | <img src="./docs/login.png" width="180" alt="Login" /> | <img src="./docs/forget_password.png" width="180" alt="Forget Password" /> | <img src="./docs/verify_otp.png" width="180" alt="Verify OTP" /> | <img src="./docs/reset_password.png" width="180" alt="Reset Password" /> |

| Home | Movie Details | Search | Favourite | Profile |
| :---: | :---: | :---: | :---: | :---: |
| <img src="./docs/home.png" width="180" alt="Home" /> | <img src="./docs/details.png" width="180" alt="Movie Details" /> | <img src="./docs/search.png" width="180" alt="Search" /> | <img src="./docs/favourite.png" width="180" alt="Favourite" /> | <img src="./docs/profile.png" width="180" alt="Profile" /> |

---

## Getting Started

### Prerequisites
- **Android Studio** (latest recommended)
- **Android SDK** with `minSdk 28` (Android 9.0) or higher
- A [TMDB API key](https://www.themoviedb.org/settings/api)
- A running instance of the backend auth/user API

### Setup
1. Open the project in **Android Studio**.
2. Add the following entries to `local.properties` in the project root:

```properties
TMDB_API_KEY=your_tmdb_api_key
TMDB_BASE_URL=https://api.themoviedb.org/3/
API_BASE_URL=https://your-backend-api-url/
```

> `local.properties` is ignored by Git—do not commit your API keys.

3. Sync Gradle dependencies and run the `app` configuration on an emulator or physical device.

### Build from Command Line

```bash
./gradlew assembleDebug
```

On Windows:

```powershell
.\gradlew.bat assembleDebug
```

---

## Technical Details

### Tech Stack

| Area | Libraries / Tools |
| :--- | :--- |
| **Language** | Kotlin `2.2.10` |
| **UI** | Jetpack Compose, Material 3 (BOM `2026.02.01`) |
| **Navigation** | Navigation Compose `2.10.2` (type-safe routes via Kotlin Serialization) |
| **Networking** | Retrofit `2.11.0`, Gson Converter, OkHttp interceptor |
| **Images** | Coil Compose `2.7.0` |
| **Persistence** | DataStore Preferences `1.3.0` (`auth_preferences`) |
| **Build** | AGP `9.5.3`, `minSdk` 28, `compileSdk` / `targetSdk` 37, Java 11 |

### Project Structure

```text
app/src/main/java/com/example/moviediscovery/
├── MainActivity.kt
├── TokenManager.kt                 # DataStore wrapper for access_token
├── apiService/
│   ├── AuthApiService.kt           # Auth endpoints (register, login, OTP, me, logout)
│   ├── MovieApiService.kt          # TMDB API endpoints + API key interceptor
│   └── UserApiService.kt           # User endpoints (favourites, update, delete)
├── models/                         # Data models (Login, Register, Movie, Details)
├── navigation/
│   ├── AppRoutes.kt                # @Serializable route definitions
│   └── MainApp.kt                  # NavHost with AuthGraph & MainGraph
└── ui/
    ├── auth/                       # Splash, Login, Register, Forgot/Verify/Reset
    ├── credit/                     # AllCreditsScreen & ViewModel
    ├── favourite/                  # FavouriteScreen & ViewModel
    ├── home/                       # HomeScreen, AllMovies, lists & skeletons
    ├── movieDetails/               # MovieDetailsScreen, skeleton & ViewModel
    ├── profile/                    # ProfileScreen & update/delete dialogs
    ├── review/                     # AllReviewsScreen & ViewModel
    ├── search/                     # SearchScreen & ViewModel
    └── theme/                      # Material 3 colors, typography & theme
```

### API Overview

#### Auth & User API (`API_BASE_URL`)
- `POST auth/register` — Register a new user
- `POST auth/login` — Sign in and receive an `access_token`
- `POST auth/forget-password` — Request password reset OTP
- `POST auth/verify-otp` — Verify reset OTP
- `POST auth/reset-password` — Set a new password
- `POST auth/logout` — Log out (requires `Authorization` header)
- `GET auth/me` — Fetch current user profile & favourite movie IDs
- `POST users/add-favourite-movie` — Toggle/add a favourite movie
- `PUT users/` — Update user name
- `DELETE users/` — Delete user account

#### TMDB API (`TMDB_BASE_URL`)
- `GET movie/now_playing` — Now playing movies (paginated)
- `GET movie/popular` — Popular movies (paginated)
- `GET genre/movie/list` — Movie genres
- `GET movie/{id}?append_to_response=credits,crews,videos,reviews` — Full movie details
- `GET movie/{id}/reviews` — Movie reviews (paginated)
- `GET movie/{id}/credits` — Movie cast and crew
- `GET search/movie` — Search movies by query (paginated)

