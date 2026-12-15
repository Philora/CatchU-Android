# CatchU Android

CatchU is a social meetup app. Users sign in by phone OTP, Google or Facebook, sync friends from contacts, Google and Facebook, see which friends live in their city, and plan meetings with them.

The 40-day build plan is in [plan.md](plan.md). Days 1–20 build this app; Days 21–40 build the Spring Boot backend in `CatchU-Backend`.

## Requirements

- Android Studio (latest stable) or the command line with JDK 21
- Android SDK platform 37 (compileSdk and targetSdk 37, minSdk 26)

## Build variants

| Flavor (`backend`) | What it talks to |
|---|---|
| `mock` | In-memory fake backend (`FakeCatchUApi`, from Day 3). Default for Days 1–38. |
| `prod` | The real CatchU backend over Retrofit (wired on Day 39). |

Build types are `debug` and `release`, so the variants are `mockDebug`, `mockRelease`, `prodDebug` and `prodRelease`. The mock and debug builds get application id suffixes (`com.catchu.app.mock.debug`), so they can be installed alongside each other.

## Common commands

```bash
./gradlew installMockDebug          # build and install on a device or emulator
./gradlew testMockDebugUnitTest     # unit tests
./gradlew ktlintCheck detekt        # style and static analysis
./gradlew ktlintFormat              # auto-fix style issues
./gradlew lintMockDebug             # Android Lint
```

Run `./gradlew ktlintCheck detekt lintMockDebug testMockDebugUnitTest` before opening a PR. CI (`.github/workflows/ci.yml`) runs the same checks plus `assembleMockDebug`.

## Workflow

Each plan day is one branch and one pull request:

1. Branch `feat/dNN-<slug>` off `main`.
2. Implement that day's scope, with tests.
3. Open a PR titled `[DNN] <title>` using the template.
4. Merge once CI is green, then start the next day.

## Code style

- Kotlin style comes from ktlint (`android_studio` code style), configured in `.editorconfig`.
- Detekt runs with the default rules plus the overrides in `config/detekt/detekt.yml`, which allow PascalCase `@Composable` functions.
