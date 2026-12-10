# Garmin Connect Feed

[![Build](https://github.com/paufregi/GarminConnectFeed/actions/workflows/build.yaml/badge.svg)](https://github.com/paufregi/GarminConnectFeed/actions/workflows/build.yaml)
[![CodeQL](https://github.com/paufregi/GarminConnectFeed/actions/workflows/codeql.yml/badge.svg)](https://github.com/paufregi/GarminConnectFeed/actions/workflows/codeql.yml)
<img align="right" width="150" height="150" src="assets/logo.png" alt="logo" >

**ConnectFeed** is an Android application that bridges the gap between Renpho Health, Strava and Garmin Connect.
It allows you to easily synchronize your weight and body composition data from the Renpho Health app directly to your Garmin Connect account.
Additionally, ConnectFeed provides a user-friendly way to update Garmin and Strava activities using custom profiles.

## Key Features

*   **Renpho Health to Garmin Connect Sync:** Easily synchronize your weight and body composition data from the Renpho Health app directly to your Garmin Connect account.
*   **Custom Activity Profiles:** Update your Garmin activities using predefined profiles tailored to your specific needs.
*   **Strava Integration:** Enhance your Strava experience by updating activity details directly from ConnectFeed. This includes the ability to:
    *   **Update Activity Name:** Customize the name of your Strava activity, either by using a predefined profile or by copying over the corresponding name from the Garmin activity.
    *   **Update Activity Description:** Add additional details to your Strava activity description, such as training effect data or a cheeky note.
    *   **Set Commute Flag:** Mark your Strava activities as commutes, for better tracking and analysis.

## Getting Started

### Building from Source
```shell
./gradlew build
```

### Renpho API configuration

Set `renpho.encryption_secret` in the ignored root `local.properties` file to
the Renpho `EncryptionSecret` from the
[reference configuration](https://github.com/forkerer/RenphoGarminSync-CLI/blob/HEAD/RenphoGarminSync.Console/config.json).
Do not commit the value. It is exposed as `BuildConfig.RENPHO_ENCRYPTION_SECRET`;
this keeps it out of source control, but does not hide it in the APK.
Constructing a Renpho client without a valid AES key fails explicitly.

The API layer provides separate `RenphoAuth` (login and token expiry) and
`Renpho` (device counts, family members, and paginated measurements) Retrofit
interfaces. A shared interceptor handles Renpho's encrypted JSON protocol.
Pass the token and user ID explicitly to authenticated calls; measurements also
require user IDs and a table name from the device-count response.
HTTP results use Retrofit `Response`; successful HTTP responses retain Renpho's
`code`, `msg`, and decrypted typed `data` (`isSuccessful` means code `101`).
Non-2xx response bodies are preserved unchanged. Invalid encrypted responses
raise an IO error.

### Renpho repository workflow

`AuthRepository.renphoLogin(email, password, areaCode = "US")` logs in, validates
the token's expiry, and saves the token, account user ID, and expiry in the
encrypted `AuthStore`. Passwords are not stored. `getRenphoToken()` exposes the
stored session flow; `clearRenphoToken()` disconnects only Renpho.

After login, `RenphoRepository.getLatestWeight()` returns
`Result<BodyScaleDto?>` for the logged-in user. It discovers their scale tables,
reads all pages (the API does not document sorting), and selects the greatest
`timeStamp`. An empty result is `Result.success(null)`; HTTP, Renpho application,
invalid measurement, and storage/network errors are failures, not empty results.
The DTO retains the API's weight unit and optional body-composition values;
no units are converted or missing composition values fabricated.

For family members or a specific scale table, use `getUsers()` and
`getScales(userId)` to discover selections, then call
`getLatestWeight(userId = selectedUserId, tableName = selectedTableName)`.
Omitting the table checks all scale tables belonging to the selected user.
Selections are supplied per call, not persisted. Scale tables group measurement
data; they are not necessarily individual physical devices.

Expired or server-rejected sessions return a failure requiring another login;
there is no automatic reauthentication, UI, or sync behavior.

### Running Tests

#### Unit Tests
```shell
./gradlew test
```

#### Android Instrumented Tests
```
./gradlew pixel10Check
```
