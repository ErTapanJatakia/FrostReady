# FrostReady backend contract

This document is the integration boundary for the later Google AI Studio UI/UX transformation.

## Architecture ownership
- `MainActivity` is the Android presentation layer.
- `FrostRepository` is the application data contract.
- `SqliteFrostRepository` is the local persistence adapter and exposes a targeted `task(id)` lookup for reminder delivery.
- `FrostDatabase` owns SQLite schema, SQL and schema upgrades.
- `FrostValidation` owns reusable input/domain validation and is covered by JVM tests for ISO dates, normalization and category allow-listing.
- `FrostDashboardSnapshot` is the pure dashboard projection for task totals, completion, overdue counts and date-sorted due items.
- `LocalReminderScheduler` and its broadcast receivers own local reminder delivery; reconciliation is serialized across scheduler instances in the process.

A redesigned UI should call repository operations and render domain models. It should not execute SQL, construct ContentValues, or duplicate date/category validation.

## Domain models
- `ChecklistTask(id, title, category, dueDate, completed)`
- `SupplyItem(id, title, quantity)`
- `MaintenanceRecord(id, title, date, notes)`

Dates are nullable ISO-8601 calendar dates in `yyyy-MM-dd` format. Empty optional dates are represented as null in the domain layer.

`FrostDashboardSnapshot.from(tasks, today)` is deterministic and Android-independent. It excludes completed tasks and malformed/empty dates from due items, orders valid due items by date and then stable task ID, and reports overdue counts against the supplied local date. Pass one captured `LocalDate` per render so the dashboard uses a consistent day boundary.

## Repository contract
`FrostRepository` exposes typed reads and writes for checklist tasks, supplies and maintenance records. `task(id)` performs a single-row lookup and returns null for missing or non-positive IDs; reminder delivery uses this targeted read instead of loading the full checklist. Checklist tasks, supplies and maintenance records support add, update and delete; checklist tasks also support completion toggling. Mutations require positive record IDs and fail explicitly when the target row no longer exists. Implementations must remain local/offline and preserve the existing SQLite database and its user data.

Use `SqliteFrostRepository(context)` on Android. Close it with the owning lifecycle. Do not instantiate `FrostDatabase` from UI code.

## Database lifecycle
- Current schema version: 2.
- Version 1 to 2 migration adds non-unique indexes for task due date, task category and maintenance date.
- SQLite connections enable foreign-key enforcement and `secure_delete` as defence-in-depth; this does not encrypt the database.
- Instrumentation coverage creates a representative V1 database, upgrades it, checks task/supply/maintenance row preservation and verifies all expected indexes.
- Instrumentation coverage exercises task, supply and maintenance create/update/delete paths, including task completion and trimmed input persistence.
- Instrumentation coverage verifies targeted task lookup returns the requested row only, handles missing/non-positive IDs, and rejected task/maintenance updates leave existing records unchanged.
- Instrumentation coverage verifies missing-row mutations and invalid IDs fail explicitly, invalid dates/categories/blank required fields do not persist partial records, and the configured SQLite PRAGMAs are active.
- Instrumentation coverage runs SQLite `PRAGMA integrity_check` after mixed writes and asserts the app manifest disables Android backup and does not request `INTERNET`.
- The migration does not recreate, clear or rewrite existing user tables or rows.
- Future schema changes must increment the database version and provide a forward migration. Never use destructive migration for ordinary upgrades.

## Validation
Use `FrostValidation` for:
- Real ISO calendar-date validation.
- Normalizing optional dates.
- Required text normalization for task, supply, maintenance titles and inventory quantities.
- Allow-listed checklist categories: Heating, Insulation, Safety, Supplies.

Inventory quantities are required and trimmed at the persistence boundary. Blank quantities must be rejected for both insert and update; failed updates must leave the existing quantity unchanged.

Do not silently coerce malformed dates into a different date.

## Reminders
Incomplete tasks with valid due dates receive a local inexact reminder at 09:00 in the device's current time zone. A task due today is scheduled only if 09:00 is still in the future. Overdue, completed, invalid-date and deleted tasks have no pending reminder. The scheduler reconciles its previously scheduled task IDs to cancel stale alarms. Each OS alarm cancellation and scheduling operation is isolated: an operational exception is logged and does not prevent remaining tasks from being reconciled or crash activity rendering. The full desired set is attempted again on subsequent syncs, while the receiver independently revalidates task state before showing any notification. Failed cancellations of stale/deleted task alarms remain in the persisted reconciliation set until a later sync successfully cancels them; this prevents a deleted task's alarm from becoming permanently untracked. Legacy pre-URI PendingIntent cancellation is restricted to positive task IDs that fit the original 32-bit request-code range; newer Long IDs are never truncated into a potentially unrelated legacy request code. Notification channel creation is best-effort during scheduler initialization, and channel creation/delivery failures are contained at the receiver boundary so an OS notification-policy/service failure does not crash activity startup or reminder delivery. A process-wide lock prevents activity and receiver scheduler instances from interleaving their reconciliation transactions; the resulting ID set is synchronously committed to preferences so abrupt process termination does not discard the latest bookkeeping.

Tapping a reminder opens the canonical frostready://open/task/{id} URI. MainActivity parses only positive decimal IDs without overflow, re-reads the matching task from the current repository snapshot, and shows a focused task card; a deleted task is reported as unavailable instead of displaying stale notification text. The URI is parsed again in onNewIntent so taps received while the activity is already alive refresh the focused card. This is navigation convenience, not an authorization boundary.

Android 13+ notification permission is runtime-controlled. If permission is revoked between the permission check and notification delivery, the receiver suppresses the resulting `SecurityException` instead of crashing. Rescheduling work after boot or a clock/time-zone change runs asynchronously, closes its repository in a finally block, logs recoverable failures and always finishes the broadcast's pending result. Do not add a network reminder service or exact-alarm dependency.

## CI validation contract
- Linux CI builds the debug app, compiles the Android instrumentation APK and runs JVM unit tests. Dependency resolution includes Google's Maven Central mirror before canonical Maven Central to reduce transient HTTP 429 failures.
- The separate API 35 x86_64 emulator job creates and starts an AVD explicitly on Ubuntu with TCG software emulation, waits for Android boot and Package Manager readiness, then executes `:app:connectedDebugAndroidTest`. Actual test execution must be verified from the job result.
- Workflow concurrency is grouped by PR/branch and cancels superseded runs. A cancelled run is not a test result; verify the newest commit run.
- JVM coverage includes reminder delivery revalidation (missing, mismatched, completed, overdue, future-dated, malformed-date and blank-title tasks), strict deep-link parsing (canonical positive IDs only; malformed, query-bearing, negative, zero and overflowing IDs rejected), and allow-listed lifecycle broadcasts for reminder rescheduling.
- A successful build job alone is not equivalent to a successful emulator instrumentation run. Both jobs must pass before the automated validation gate is green.

## Non-negotiable product constraints
- Package ID remains `com.frostready.app`.
- Preserve version 1.0.0 until release owner approval.
- No accounts, backend servers, analytics, advertising, paid APIs or network dependency.
- Keep SQLite records compatible; do not replace or reset the database during UI redesign.
- Keep Russian and English (India) localization.
- Keep phone and tablet layouts responsive.

## UI transformation acceptance
After Google AI Studio changes are imported, verify:
1. All screens use the repository contract rather than direct SQL.
2. Add, edit, completion and delete operations still persist after process restart.
3. Reminder scheduling still reflects task edits, completion and deletion.
4. Date and category validation still use the shared rules.
5. No new INTERNET permission, SDK, cloud service or paid dependency was introduced.
6. Existing application ID, signing identity and version remain unchanged.

## Local data and failure handling
- Android instrumentation coverage verifies committed task, inventory and maintenance records survive closing and reopening the SQLite helper, and the reopened database still passes `PRAGMA integrity_check`.
- Android instrumentation coverage verifies the local reminder scheduler creates its notification channel with the expected localized name and description on Android 8+.
- Regression coverage verifies blank-title updates are rejected for tasks, supplies and maintenance records without changing the previously committed rows.
- The manifest requests only notification and boot-completed permissions; it does not request INTERNET. Android backup is disabled and reminder receivers are not exported. The launcher activity is exported for launcher access.
- SQLite data is stored in the app's private storage, not encrypted by the application. Device compromise, privileged access or an unlocked device can expose records. secure_delete is not a guarantee of forensic erasure. Do not store secrets in titles or notes.
- Inventory and maintenance editors retain entered values when persistence fails; dismiss only after a successful write. Validation errors remain in the editor. A successful write refreshes the dashboard.
- Failed delete operations for checklist, inventory and maintenance records now trigger a fresh dashboard read after showing the error. This avoids leaving stale rows visible when the underlying record changed or disappeared between the last render and the attempted delete.
- Startup of the SQLite repository and local reminder scheduler is guarded. If local service initialization fails, the activity presents the localized recovery state and a retry action instead of terminating during startup; retry recreates the local services as a unit.
- Activity refresh reads the task, maintenance and inventory collections as one guarded snapshot. If any local read fails, the screen presents a retry path instead of crashing or displaying a misleading partial dashboard; the recovery message is localized in Russian and English (India), and no records are modified by this recovery path.
- Reminder reconciliation is guarded independently during render and resume. Alarm/preferences failures are logged and do not prevent local records from being displayed or edited; the next lifecycle/render sync retries reconciliation. Repository close failures are logged during activity teardown.
- `onResume()` delegates to the guarded render path instead of reading tasks and synchronizing reminders a second time. The render path uses the already-loaded task snapshot for one reconciliation attempt, avoiding duplicate SQLite reads and duplicate alarm submissions on every resume.
- Notification availability checks cover Android's app-wide notification switch, Android 13+ runtime permission, and Android 8+ reminder-channel existence/importance. If the app or reminder channel is blocked, the dashboard exposes the notification-settings recovery action. Opening app notification settings falls back to app details settings when the platform cannot resolve the preferred settings screen.
- Runtime permission prompting is separate from recovery detection: the app requests `POST_NOTIFICATIONS` only when the Android 13+ runtime permission is missing. App-wide or channel-level blocks with permission already granted are surfaced as a settings recovery state instead of repeatedly prompting for a permission the user already granted. A pure policy object covers the four availability inputs in JVM tests.
- Notification permission denial must not block local record management. Inexact reminders may be delayed by the operating system; device verification remains required.


Notification-permission recovery: on Android 13 and later, when POST_NOTIFICATIONS is not granted, the dashboard displays a localized status card and an action that opens this app's notification settings. The activity refreshes its state on resume so the card disappears after permission is enabled. Denial does not block local checklist, inventory or maintenance operations; reminders remain best-effort until permission is granted.


## Atomic dashboard read snapshot

- The repository exposes a dashboard snapshot containing checklist tasks, maintenance records and inventory supplies.
- SQLite reads all three collections inside one non-exclusive read transaction. This prevents the dashboard from mixing rows observed before and after a concurrent committed write.
- The reminder reconciler consumes the task list from that same snapshot; it does not perform an additional checklist query during the render path.
- The snapshot is read-only and does not alter persistence schema or database version.


## Emulator CI execution environment

- The hosted Ubuntu instrumentation job uses Android Emulator TCG software CPU emulation by setting ANDROID_I_WANT_MY_TCG=yes. This is required on runners without KVM when using emulator versions that reject -accel off unless TCG is explicitly enabled.
- The emulator job is a separate verification gate from JVM unit tests and APK compilation. A successful build job does not establish that Android instrumentation tests executed.

## Instrumentation runner health checks

- The hosted Ubuntu runner uses TCG software CPU emulation because KVM is unavailable. `ANDROID_I_WANT_MY_TCG=yes` is scoped to the instrumentation job.
- The emulator is created and started explicitly rather than delegated to android-emulator-runner. Both `avdmanager` and the emulator receive the same explicit `ANDROID_USER_HOME` and `ANDROID_AVD_HOME`; CI asserts the AVD configuration and data directory exist before launch. CI waits for `sys.boot_completed=1`, then separately verifies that Android Package Manager responds. On this disposable, software-emulated CI device only, the lightweight API 35 AOSP image is used (FrostReady has no Google Play Services dependency), emulator CPU/memory are bounded to leave host resources for Gradle, and Android's package verifier is disabled for ADB test installs to avoid first-boot integrity-verification timeouts under CPU starvation; this does not modify the app or production devices. The workflow then invokes `:app:connectedDebugAndroidTest`.
- On failure, the workflow captures the emulator process log and a bounded logcat tail. Emulator boot completion is not considered a successful instrumentation run.