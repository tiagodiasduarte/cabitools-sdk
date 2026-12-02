<p align="center">
  <img src="docs/images/cabitools-icon.svg" alt="Cabitools icon" width="128">
</p>

# Cabitools

[![Maven Central](https://img.shields.io/maven-central/v/pt.tiagodiasduarte.cabitools/cabitools-sdk-application)](https://central.sonatype.com/artifact/pt.tiagodiasduarte.cabitools/cabitools-sdk-application)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

An in-app debug and QA tools screen for Android apps, built with Jetpack Compose.

Add it to the debug and QA builds of an app, and open it from anywhere with
`Cabitools.open(context)`.

## Requirements

- minSdk 24
- compileSdk 36 or later in the host app (required by the AndroidX versions the SDK uses)
- OkHttp 4.12 or later in the host app. OkHttp is a `compileOnly` dependency: the SDK uses
  your app's OkHttp version and doesn't bring its own.

## Features

The screen shows these sections, in this order:

- **Application**: version name, version code and app id of the host app.
- **Device**: manufacturer and model, Android version and API level.
- **Logs**: the HTTP calls made through the Cabitools OkHttp interceptor, with their request
  and response headers and bodies. Sensitive headers are redacted before they're saved.

And for production builds:

- **No-op artifact**: the same public API, doing nothing, so the app's code compiles unchanged
  and production never ships the screen or records traffic.

## Getting Started

Cabitools is published to Maven Central. Use the SDK in debug and QA builds, and the no-op in
production builds:

```kotlin
dependencies {
    debugImplementation("pt.tiagodiasduarte.cabitools:cabitools-sdk-application:0.1.0-alpha01")
    releaseImplementation("pt.tiagodiasduarte.cabitools:cabitools-sdk-application-no-op:0.1.0-alpha01")
}
```

Open the screen from anywhere you have a `Context`:

```kotlin
val context = LocalContext.current
Button(onClick = { Cabitools.open(context) }) {
    Text("Open Cabitools")
}
```

`Cabitools.open` works with an Activity or the Application context. The screen is an
SDK-owned, non-exported Activity that is merged into the host manifest automatically. It
needs no theme, DI framework or manifest entries from the host app.

### HTTP logs

Add the SDK interceptor to the OkHttp client your Retrofit instance uses. Every call through
that client is recorded and shown under **Logs > Open Logs**:

```kotlin
private fun sampleClient(context: Context): OkHttpClient = OkHttpClient.Builder()
    .addInterceptor(
        Cabitools.httpInterceptor(context) {
            retention = Retention.ONE_DAY
            maxContentLength = MAX_STORED_BODY_BYTES
            redactHeaders("X-Api-Key")
            hideHeaders("X-Internal-Trace")
        },
    )
    .build()
```

All options are optional:

| Option                             | Default                        | Effect                                                                                                                                         |
|------------------------------------|--------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------|
| `retention`                        | `Retention.ONE_DAY`            | `ONE_HOUR`, `ONE_DAY` or `ONE_WEEK`. Older logs are deleted.                                                                                   |
| `maxContentLength`                 | `250_000L`                     | Bytes stored per request and per response body. Longer bodies are stored truncated and marked; the real size is still shown. Must be positive. |
| `redactHeaders(...)`               | none                           | Extra headers whose value is stored as `****`.                                                                                                 |
| `hideHeaders(...)`                 | none                           | Headers that are not stored at all.                                                                                                            |
| `redactDefaultHeaders`             | `true`                         | Stores `Authorization`, `Proxy-Authorization`, `Cookie` and `Set-Cookie` as `****`.                                                            |

Header names match case-insensitively. Rules apply **before** a log is saved: the real values
are sent to the server, but never stored. Changing the rules only affects new logs.

What to know:

- At most **500** logs are kept, newest first. The oldest are deleted when there are more,
  and logs older than the retention period are deleted and hidden.
- The interceptor never changes the call: the app gets the same status, headers and full body.
- A call is logged when its response body is fully read or closed. Retrofit always closes
  bodies; if you use OkHttp directly, close every `Response`, as OkHttp requires.
- Binary bodies (images, protobuf...) are recorded by size only. Bodies the app asked to receive
  compressed (its own `Accept-Encoding`) are not stored as text.
- Logs are stored on the device, in the SDK database `cabitools_http_logs.db`. Anything you
  don't redact or hide (request and response bodies included) is readable on that device and
  in shared logs. Keep `cabitools-sdk-application` out of production builds.
- One database serves the whole process. If you create several interceptors with different
  options, the retention of the most recently created one applies.

## License

Cabitools is distributed under the terms of the MIT [License](./LICENSE). See the license for more information.
