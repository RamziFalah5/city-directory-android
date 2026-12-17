# City Directory

An Android app that fetches the JSONPlaceholder user directory with Volley. Search by name or city, then select a result to see its contact information, workplace and address.

## Run

1. Open this folder in Android Studio with JDK 17 or newer and Android SDK 35.
2. Sync Gradle and run the `app` module on an emulator or phone running Android 7.0 (API 24) or newer.
3. Keep internet access enabled for the GET request.

On Windows, run `gradlew.bat assembleDebug` to build the debug APK. On macOS or Linux, run `./gradlew assembleDebug`.

## Implementation

- `DirectoryActivity` requests the user array with Volley's `JsonArrayRequest` and handles loading, empty and retry states.
- `DirectoryAdapter` binds searchable results to a RecyclerView.
- `PersonActivity` opens from an explicit Intent and displays the selected record.

Data source: [JSONPlaceholder users](https://jsonplaceholder.typicode.com/users).
