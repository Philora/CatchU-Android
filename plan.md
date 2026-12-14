# CatchU: Android App (from scratch) then Spring Boot Backend, 40-Day Plan

## Context
CatchU is a social meetup app:
1. Users sign in with a mobile number (OTP) or with Google or Facebook.
2. They grant permission to sync friends from phone contacts, Google and Facebook.
3. The app shows which of those friends live in the user's city.
4. Users set up meetings with those friends.

Both the Android app and the backend are built **from scratch**:
- `CatchU-Prod/CatchU-Android` exists but is empty. Its remote is `git@github.com:Philora/CatchU-Android.git`.
- `CatchU-Prod/CatchU-Backend` is a new repo.

The main goal is **learning**: Android first (Days 1–20), then the Java Spring backend (Days 21–40). The plan is **contract-first** so the app never waits on a server:
- Day 3 writes the API as an OpenAPI spec (`openapi.yaml`).
- Until Day 39 the app runs against a fake in-memory backend (`mock` flavor).
- The backend then implements the same contract.
- Day 39 switches the app to the real backend (`prod` flavor).

**Decisions:** modular-monolith Spring Boot backend; Docker / self-hosted infra; **one task per day, each ending in one pull request**. The schedule is 20 days for Android and 20 for the backend. The original 20 days only covered the backend, so building the app from scratch doubles it.

---

## Part A: Android app (Days 1–20), repo `CatchU-Android`

### Android stack
| Concern | Choice |
|---|---|
| Language / UI | Kotlin 2.x, Jetpack Compose, Material 3 |
| Architecture | MVVM with unidirectional data flow (`UiState` + events), repository pattern, single `:app` module packaged by feature |
| DI | Hilt |
| Async | Coroutines + Flow (tested with Turbine) |
| Navigation | Navigation Compose (type-safe routes) |
| Network | Retrofit + OkHttp + kotlinx.serialization |
| Local data | Room (cache), DataStore (prefs), Tink/EncryptedSharedPreferences (tokens) |
| Background | WorkManager (contact sync) |
| Auth SDKs | Credential Manager (Google), Facebook Login SDK |
| Phone | libphonenumber-android |
| Images | Coil (Photo Picker for avatar) |
| Push | Firebase Cloud Messaging |
| Testing | JUnit, MockK, Turbine, Compose UI tests |
| Quality / CI | ktlint, detekt, Android Lint, GitHub Actions |
| Build | Version catalog (`libs.versions.toml`); flavor dimension `backend` = `mock` / `prod`; build types `debug` / `release` |

### Package layout (`com.catchu.app`)
```
core/      designsystem, network, database, datastore, session, common (Result, dispatchers)
feature/   auth, onboarding, consent, sync, friends, meetings, notifications, profile
navigation/  CatchUNavHost, routes
```
The `mock` flavor binds `FakeCatchUApi`, an in-memory implementation with seeded users, friends and meetings. The `prod` flavor binds the Retrofit `CatchUApi`.

### Day 1: Project bootstrap and CI
- New Compose project (minSdk 26, targetSdk latest) with the version catalog, `mock`/`prod` flavors, ktlint and detekt.
- `.editorconfig`, README, PR template.
- GitHub Actions: `assembleMockDebug`, unit tests, lint, detekt.
- **Learn:** Gradle KTS, build variants, Compose basics.
- **PR:** `[D01] Bootstrap CatchU Android project + CI`

### Day 2: App skeleton, theme and navigation
- Hilt setup. Material 3 theme with colors, typography and dark mode.
- `CatchUNavHost` with these graphs:
  - Splash
  - Auth (phone, OTP, social)
  - Onboarding
  - Main, with a bottom bar for Friends, Meetings and Profile
- Placeholder screens and a base `UiState` pattern.
- **Learn:** Hilt, Navigation Compose, state hoisting.
- **PR:** `[D02] Hilt, design system, navigation skeleton`

### Day 3: API contract, network layer and fake backend
- Hand-write `docs/api/openapi.yaml` covering auth, me, cities, consents, contacts sync, friends, meetings, devices and notifications. Endpoints are listed in Part B. This contract is the source of truth for both repos.
- Retrofit `CatchUApi`, DTOs, OkHttp logging, and a `NetworkResult` error mapper for RFC 7807 problem responses.
- `FakeCatchUApi` with seeded data and an artificial delay.
- **Learn:** REST contract design, Retrofit, serialization.
- **PR:** `[D03] OpenAPI contract, Retrofit layer, in-memory fake backend`

### Day 4: Session management
- Encrypted token store and `SessionRepository` exposing `Flow<AuthState>`.
- OkHttp `AuthInterceptor` adds the bearer token. A `TokenAuthenticator` refreshes it on 401.
- Splash routes the user to Auth, Onboarding or Main.
- **Learn:** DataStore, interceptors, auth flows.
- **PR:** `[D04] Secure session storage, token refresh, splash routing`

### Day 5: Phone OTP login
- Phone screen with country picker and E.164 validation.
- OTP screen with a 6-digit input, resend countdown and error states.
- ViewModels with unit tests (MockK + Turbine).
- **Learn:** form state, ViewModel testing.
- **PR:** `[D05] Mobile number OTP login screens`

### Day 6: Google Sign-In
- Credential Manager `GetGoogleIdOption` → ID token → `POST /v1/auth/google`.
- Google Cloud console setup notes (SHA-1 fingerprints, web client id).
- **Learn:** Credential Manager, OAuth basics.
- **PR:** `[D06] Google Sign-In via Credential Manager`

### Day 7: Facebook Login
- Facebook SDK with `public_profile`, `email` and `user_friends` → access token → `POST /v1/auth/facebook`.
- Error and cancel handling. Setup notes for the Facebook app id and key hash.
- **Learn:** third-party SDK integration, Activity Result APIs.
- **PR:** `[D07] Facebook Login`

### Day 8: Onboarding: profile, city and avatar
- Name entry and a city search with debounced `GET /v1/cities?query=`.
- Avatar from the Photo Picker, uploaded to a presigned URL (no-op in `mock`).
- **Learn:** Flow operators (`debounce`, `flatMapLatest`), the Photo Picker.
- **PR:** `[D08] Onboarding profile, city picker, avatar upload`

### Day 9: Room and offline-first repositories
- Room database with entities and DAOs for friends, meetings and notifications.
- Repositories follow network → Room → UI `Flow`. Migration test setup.
- **Learn:** Room, single source of truth.
- **PR:** `[D09] Room cache + offline-first repositories`

### Day 10: Permissions and consent
- Consent screens per source (Contacts, Google, Facebook) that explain what is uploaded.
- `READ_CONTACTS` runtime-permission flow with rationale and a "permanently denied" path to settings.
- `PUT /v1/me/consents/{source}`.
- **Learn:** runtime permissions, privacy UX.
- **PR:** `[D10] Sync consent screens + contacts permission flow`

### Day 11: Phone contacts sync
- Read numbers from `ContactsContract`, normalise them to E.164, SHA-256 hash them, and upload in batches of 1,000 to `POST /v1/contacts/sync`.
- `ContactSyncWorker` (WorkManager) runs a one-off sync plus a periodic weekly delta sync. Progress UI.
- **Learn:** ContentResolver, WorkManager, hashing.
- **PR:** `[D11] Phone contact hashing + WorkManager sync`

### Day 12: Google and Facebook friend sync
- Google: request the `contacts.readonly` scope through the Identity `AuthorizationClient` and send the server auth code to `POST /v1/contacts/sync/google`.
- Facebook: send the token to `POST /v1/contacts/sync/facebook`.
- Sync status screen.
- **Learn:** incremental OAuth scopes.
- **PR:** `[D12] Google contacts & Facebook friends sync`

### Day 13: Friends list (same city)
- Friends tab with "In my city" and "All" filters, Paging 3 with `RemoteMediator` over Room, pull to refresh, and empty, loading and error states.
- **Learn:** Paging 3, LazyColumn performance.
- **PR:** `[D13] Same-city friends list with paging`

### Day 14: Friend detail, hide/block and invite
- Friend detail screen showing sources (contacts, Google, Facebook) and a "Plan a meeting" CTA.
- Hide and block actions.
- Invite contacts who aren't on CatchU through the Android share sheet.
- **Learn:** navigation arguments, intents.
- **PR:** `[D14] Friend detail, hide/block, invite via share`

### Day 15: Create meeting
- Form with title, friend multi-select, Material 3 date and time pickers, place name and notes.
- Validation, then `POST /v1/meetings`.
- **Learn:** complex form state, pickers, time zones (`java.time`).
- **PR:** `[D15] Create meeting flow`

### Day 16: Meetings list, detail and RSVP
- Upcoming and Past tabs.
- Detail screen with participants and RSVP status. Accept, decline or maybe. The organizer can cancel.
- **Learn:** optimistic UI updates.
- **PR:** `[D16] Meetings list, detail, RSVP, cancel`

### Day 17: Reschedule and time proposals
- The organizer can edit or reschedule.
- A participant can propose a new time, and the organizer accepts or rejects it.
- Status chips for each meeting state.
- **Learn:** modelling state machines in UI.
- **PR:** `[D17] Reschedule + time proposals`

### Day 18: Push notifications
- Firebase setup and `FirebaseMessagingService`. Register the device token with `POST /v1/me/devices`.
- Notification channels. `POST_NOTIFICATIONS` permission on Android 13+.
- Deep links into meeting detail. In-app notifications list.
- In `mock`, a debug menu fires local test notifications.
- **Learn:** FCM, PendingIntents, deep links.
- **PR:** `[D18] FCM push, deep links, notifications inbox`

### Day 19: Profile and settings
- View and edit profile, change city.
- Linked accounts (link Google or Facebook).
- Manage consents (revoke purges synced data).
- Logout, logout from all devices, delete account.
- **Learn:** settings UX, destructive-action confirmations.
- **PR:** `[D19] Profile, linked accounts, consents, account deletion`

### Day 20: Polish and Android MVP quality gate
- Accessibility pass (content descriptions, touch targets, font scale) and dark-mode QA.
- Compose UI tests for the main journeys on `mock`: login → onboarding → sync → friends → create meeting → RSVP.
- R8/ProGuard rules, release signing config (with secrets in CI) and app icon/splash.
- **PR:** `[D20] Polish, UI tests, release build — Android MVP on fake backend`

---

## Part B: Spring Boot backend (Days 21–40), repo `CatchU-Backend`

### Backend stack
| Concern | Choice |
|---|---|
| Language / framework | Java 21, Spring Boot 3.4, Gradle (Kotlin DSL) |
| Modularity | Spring Modulith (module verification + domain events) |
| Data | PostgreSQL 16, Flyway, Spring Data JPA; Redis 7; MinIO (S3) |
| Security | Spring Security, RS256 JWT access token + rotating refresh token, Bucket4j |
| Integrations | Google ID-token verifier + People API, Facebook Graph, SMS (MSG91/Twilio behind an interface), Firebase Admin (FCM) |
| Jobs | `@Scheduled` + ShedLock |
| Docs / contract | springdoc-openapi, checked against `openapi.yaml` from Day 3 |
| Tests | JUnit 5, Testcontainers, RestAssured, WireMock |
| Ops | Docker, Docker Compose, Caddy (TLS), Prometheus + Grafana, GitHub Actions → GHCR |

### Modules (`com.catchu`)
`shared`, `auth`, `user`, `city`, `consent`, `contacts`, `friends`, `meeting`, `notification`.

Modules interact only through public APIs and events such as `UserRegistered`, `UserCityChanged`, `ConsentRevoked`, `MeetingCreated` and `UserDeleted`.

### Day 21: Backend bootstrap
- Gradle project with the module packages and the Modulith `verify()` test. Spotless, README.
- GitHub Actions build and test. Actuator health.
- Copy `openapi.yaml` from the Android repo; this repo now owns the contract.
- **Learn:** Spring Boot auto-configuration, project structure.
- **PR:** `[D21] Bootstrap Spring Boot modular monolith + CI`

### Day 22: Local infrastructure and test harness
- `docker-compose.yml` with Postgres, Redis and MinIO. Profiles `local`, `test`, `prod`.
- Flyway baseline, typed `@ConfigurationProperties`, and an `AbstractIntegrationTest` using Testcontainers.
- **Learn:** Spring profiles, Testcontainers.
- **PR:** `[D22] Docker Compose infra, Flyway, Testcontainers base`

### Day 23: Core schema and city search
- Tables:
  - `users`: phone stored as encrypted value plus a hash
  - `auth_identities`: provider and subject, unique together
  - `cities`: seeded from a CSV
  - `devices`
- JPA entities and repositories. `GET /v1/cities?query=`.
- **Learn:** JPA mapping, Flyway migrations.
- **PR:** `[D23] User, identity, city, device schema + city search`

### Day 24: Security foundation
- RS256 `JwtService` (15-minute access token). Hashed refresh tokens with family-based reuse detection.
- Stateless filter chain, `@CurrentUser`, `ProblemDetail` error handler, OpenAPI bearer scheme.
- `POST /v1/auth/refresh` and `POST /v1/auth/logout`.
- **Learn:** Spring Security filter chain, JWT.
- **PR:** `[D24] JWT security, refresh rotation, error model`

### Day 25: Phone OTP authentication
- `POST /v1/auth/otp/request` and `POST /v1/auth/otp/verify`.
- OTPs are hashed in Redis with a 5-minute TTL and at most 5 attempts. Bucket4j limits per phone and per IP.
- `SmsSender` interface with a logging implementation and a real provider adapter.
- **Learn:** Redis, rate limiting.
- **PR:** `[D25] Phone OTP authentication`

### Day 26: Google and Facebook login + linking
- Verify the Google ID token, and the Facebook token through `debug_token`.
- `POST /v1/me/identities` for linking. Accounts are auto-merged only when the email is verified.
- WireMock-stubbed provider tests.
- **Learn:** token verification, external API clients.
- **PR:** `[D26] Google & Facebook login with identity linking`

### Day 27: Devices, sessions and account deletion
- `POST/DELETE /v1/me/devices` and logout-all.
- `DELETE /v1/me` soft-deletes, publishes `UserDeleted`, and a job purges the data after 30 days.
- **Learn:** domain events, scheduled jobs.
- **PR:** `[D27] Device registration, logout-all, account deletion`

### Day 28: Profile, city and avatar
- `GET/PATCH /v1/me` and onboarding flags.
- MinIO presigned PUT/GET for avatars. Publish `UserCityChanged`.
- **Learn:** S3 presigned URLs.
- **PR:** `[D28] Profile, city selection, avatar upload`

### Day 29: Consent
- `consents` table, `GET /v1/me/consents` and `PUT /v1/me/consents/{source}`.
- `ConsentRevoked` triggers a purge of that source's identifiers. Sync endpoints check consent.
- **Learn:** privacy by design.
- **PR:** `[D29] Per-source sync consent with revoke-and-purge`

### Day 30: Phone contacts matching
- `POST /v1/contacts/sync` ingests hashes and applies a server-side HMAC with a secret pepper. Stored in `contact_identifiers`.
- Match against `users.phone_hash`. On `UserRegistered`, match retroactively.
- **Learn:** batch inserts, indexing, event listeners.
- **PR:** `[D30] Hashed phone-contact sync and matching`

### Day 31: Google and Facebook sync
- Exchange the Google server auth code, page through People API connections, hash the results, then discard the token.
- Facebook `/me/friends` returns app-scoped ids, matched through identities.
- `GET /v1/contacts/sync/status`.
- **Learn:** OAuth code exchange, pagination.
- **PR:** `[D31] Google People & Facebook friends sync`

### Day 32: Friends graph
- `connections` table, created in both directions from matches.
- `GET /v1/friends?scope=city|all&cursor=` with cursor pagination.
- Hide and block. Blocking applies in both directions.
- **Learn:** keyset pagination, query design.
- **PR:** `[D32] Connections graph and same-city friends API`

### Day 33: Meetings core
- `meetings` and `meeting_participants` tables.
- Create (invitees must be connections), get, list upcoming/past, and cancel.
- Publish `MeetingCreated`.
- **Learn:** aggregate design, validation.
- **PR:** `[D33] Meetings create/list/get/cancel`

### Day 34: RSVP, reschedule and state machine
- RSVP endpoint. Reschedule resets RSVPs.
- Time proposals.
- States: PROPOSED → CONFIRMED → COMPLETED/CANCELLED. Auto-complete job. Optimistic locking with `@Version`.
- **Learn:** state machines, concurrency control.
- **PR:** `[D34] RSVP, reschedule, proposals, meeting lifecycle`

### Day 35: Notifications
- Transactional outbox via `@ApplicationModuleListener`. FCM dispatcher with retries and invalid-token cleanup.
- Events: invite, RSVP, reschedule, cancel, "friend joined in your city".
- Reminders 24 hours and 1 hour before a meeting, guarded by ShedLock. `GET /v1/notifications`.
- **Learn:** outbox pattern, distributed locking.
- **PR:** `[D35] FCM notifications via outbox + reminders`

### Day 36: Security and privacy hardening
- Global and per-endpoint rate limits. Bean Validation everywhere.
- AES-GCM encryption of PII. Audit log, security headers, CORS.
- OWASP dependency-check and Trivy in CI.
- **Learn:** application security basics.
- **PR:** `[D36] Rate limiting, PII encryption, audit log, security scans`

### Day 37: Deployment and observability
- Multi-stage `Dockerfile` (non-root).
- `deploy/docker-compose.prod.yml`: app ×2, Postgres, Redis, MinIO, Caddy for TLS.
- Prometheus and Grafana, JSON logs, nightly `pg_dump` backups.
- Deploy pipeline: build, push to GHCR, then SSH `compose up -d`.
- **Learn:** containers, reverse proxies, metrics.
- **PR:** `[D37] Production compose, TLS, monitoring, backups, deploy pipeline`

### Day 38: Contract conformance and staging
- CI test that diffs the springdoc output against `openapi.yaml` and fixes any drift.
- Seed script for demo users and cities. Staging deployment live.
- **Learn:** contract testing.
- **PR:** `[D38] OpenAPI contract conformance + staging environment`

### Day 39: Switch the Android app to the real backend
- In the **CatchU-Android** repo, the `prod` flavor gets its base URL per build type (local emulator `10.0.2.2`, staging).
- Fix integration gaps. Confirm the real OTP, Google, Facebook and FCM flows on a device.
- **PR (CatchU-Android):** `[D39] Wire prod flavor to CatchU backend`

### Day 40: End-to-end validation and go-live
- E2E suite on staging: two users sign up and sync each other, then see each other as same-city friends, then run meeting invite → RSVP → reminder push.
- k6 smoke and load test for login, sync (1,000 contacts) and friends, with p95 recorded.
- Runbook covering deploy, rollback, backup restore and key rotation. Play Store internal-testing release.
- **PR:** `[D40] E2E suite, load test, runbook, go-live checklist`

---

## Daily PR workflow
1. Branch `feat/dNN-<slug>` off `main` in the relevant repo.
2. Implement the scope with tests.
   - Android: `./gradlew lintMockDebug detekt testMockDebugUnitTest`
   - Backend: `./gradlew check`
3. Open a PR titled `[DNN] <title>`. The description covers the scope, any API/contract changes, screenshots for UI work, and how to test.
4. CI must be green. Merge before starting the next day.

## Verification
- **Android (Days 1–20):** every flow is demoable on the `mock` flavor in an emulator. Day 20 Compose UI tests cover the full journey.
- **Backend (Days 21–38):** Testcontainers integration tests run for every endpoint. Manually exercise it through Swagger UI (`/swagger-ui.html`) on `docker compose up` + `bootRun`; OTP codes appear in the logging SMS sender. The Day 38 contract test keeps the app and the server in sync.
- **End to end (Days 39–40):** run the `prod` flavor on a physical device against staging, plus the E2E suite and the k6 results.

## Prerequisites
- **Before Day 6:** a Google Cloud OAuth client (Android + web).
- **Before Day 7:** a Facebook developer app.
- **Before Day 18:** a Firebase project with `google-services.json`.
- **Before Day 21:** create the GitHub repo `Philora/CatchU-Backend`.
- **Before Day 25:** an SMS provider account.
- **Before Day 37:** a VPS and DNS for staging and production.
- **Before Day 40:** a Play Console account.
