# CountriesApp

This project is an application that displays country information on Android platform using RESTCountries API. The UI is written entirely in Jetpack Compose and follows the MVVM pattern, with use cases in a separate domain package between the ViewModels and the data layer.

## Screenshots

Splash Screen:
![Splash Screenshot](screenshots/SplashScreen.jpg)

Home Screen:
![Home Screenshot](screenshots/HomeScreen.jpg)

Detail Screen:
![Detail Screenshot](screenshots/DetailScreen.jpg)

## Features

- An impressive SplashScreen animation is shown when the application is launched and redirects to the Home Page when the animation is completed.
- On the Main Page, the country information is displayed as small cards in a lazy grid with the data received from the RESTCountries API. When the device is in an upright position, 1 country card is arranged, while in a horizontal position, 2 country cards are arranged side by side.
- Countries can be filtered by continent with the chips above the list.
- When any country card is clicked on the Home Page, navigation is made to the Detail Screen and detailed information about the country is displayed on this screen.
- Country names can be searched in the application and search queries are stored as History information. The user can view previous searches as an option when he clicks on the search field.
- Countries can be saved from any list and are shown on the Saved tab. Every tab keeps its own back stack.
- Light and dark themes follow the system setting.

## Architecture

```
app/src/main/java/com/atakandalkiran/androidcountriesapp
├── data            Room database, REST Countries API, models and CountriesRepository
├── domain/usecases One use case per screen; the only thing ViewModels talk to
├── di              Hilt modules
└── ui              One package per screen, plus common, navigation and theme
```

- Data flows one way: Room → repository → use case → ViewModel → a single `StateFlow<UiState>` → Compose. User actions travel back as function calls.
- Every screen has two composables: `…Route` connects the ViewModel, `…Screen` only takes state and callbacks. That makes screens testable without a ViewModel.
- Room is the single source of truth: the whole country catalog, saved countries (is_favorite) and search history live in the local database, and every screen observes it.
- Search is a local Room query over common, official, alternate and translated names, so it works offline.

## Technologies and Libraries Used

- Jetpack Compose with Material 3 for the whole UI, including the bottom sheets.
- Navigation Compose with type-safe (`@Serializable`) routes. Only the country name is passed to the Detail Screen, which loads the country from Room.
- Kotlin Coroutines, Flow and StateFlow for asynchronous work and state.
- Room for the local database.
- Retrofit downloads all countries from the [REST Countries](https://restcountries.com) v5 API into Room; Gson parses the responses.
- Coil for loading country flags.
- Lottie for the splash animation.
- Hilt for dependency injection.
- JUnit 4, kotlinx-coroutines-test, MockWebServer, Robolectric and Compose UI Test for testing.

## How to Start?

1. Clone this project: `git clone https://github.com/AtakannD/CountriesApp.git`
2. Open Android Studio.
3. Select 'Open' from the 'File' menu and find and open the project.
4. Get an API key from [restcountries.com](https://restcountries.com/sign-up) and add `RESTCOUNTRIES_API_KEY=your_key` to `local.properties` (git-ignored). Without it, the app shows a single sample country.
5. Start the emulator or your Android device.
6. Run the application by pressing the 'Run' button.

## Tests

```
./gradlew testDebugUnitTest          # everything below except the last row; no device needed
./gradlew connectedDebugAndroidTest  # needs an emulator or a device
```

| What is tested | How |
| --- | --- |
| API service, API key, response mapping | Real Retrofit against a local MockWebServer |
| Paging and download errors | Plain JUnit with a fake service |
| Repository: refresh rules, concurrent and cancelled refreshes, search, saved countries, history | Coroutine tests with a virtual clock and fake data sources |
| DAO queries and database migrations | Real SQLite through Robolectric |
| Use cases and ViewModels | Coroutine tests on the real repository with fake data sources |
| Screens | Compose UI tests of the stateless `…Screen` composables |
| Navigation and the app as a whole | `MainActivity` with Hilt, an in-memory database and a fake API |
| Launch on a device | Instrumented test from the splash animation to Home |

The project is set up for test-driven development: the JVM tests run in well under a minute, and shared fakes and test data are in the `testing` package. For a new behavior, first write a failing test in the layer it belongs to, make it pass with the simplest code, then refactor while the tests stay green. For a bug, start with a test that reproduces it.

`connectedDebugAndroidTest` uninstalls the app afterwards, including saved countries on that device.

## Additional Notes

- The project builds with the Android Gradle Plugin 9.5, Kotlin 2.4 and `compileSdk` 37, so it needs a recent Android Studio version.
- The first launch needs an internet connection; after that the app works offline for up to three days. The data is refreshed once it is a day old. REST Countries allows caching for at most three days, so an older copy is deleted when the app is opened; saved countries come back with the next download.
- The API key is compiled into the APK. Do not share builds made with a real key.

## Data source

Country data is provided by [REST Countries](https://restcountries.com). Its [terms](https://restcountries.com/legal/terms-of-service) do not allow redistributing the dataset, so do not publish it from this repository.

## Contribute

This project is open source and I welcome your contributions! You can report your suggestions and errors for a better application. Please create an issue in the 'Issues' section or submit a pull request directly.
