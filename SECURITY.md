# Security Policy

FrostReady is an offline-first Android household winter-readiness application. This policy describes the supported release line, security boundaries, and responsible vulnerability-reporting process.

## Supported Version

| Version | Support status |
|---|---|
| 1.0.0 (V1) | Current development/release line; security reports are welcome. |

Support status may change as releases are published. Check the repository's Releases page and this file for updates.

## Reporting a Potential Vulnerability

Please do not publish an unpatched vulnerability, exploit details, personal data, database backups, signing material, or other sensitive evidence in a public issue or pull request.

Report suspected vulnerabilities privately:

- **Email:** [cyber.litigation.advisor@gmail.com](mailto:cyber.litigation.advisor@gmail.com)
- **Subject:** FrostReady security report — brief summary

If GitHub Private Vulnerability Reporting is enabled for this repository, you may use its Security tab reporting flow instead.

Please include, where safe and practical:

1. A concise description and affected version/commit.
2. Android version and device model (avoid including device identifiers).
3. Preconditions and reproducible steps.
4. Expected and observed behaviour.
5. Impact assessment and a minimal proof of concept.
6. Whether the issue involves local data exposure, backup/restore, notifications, exported Android components, database migration, or build/release integrity.

Do not send passwords, keystore files, private keys, recovery codes, or unrelated personal information. If evidence contains household records, redact it before sending.

## What Is In Scope

Examples include:

- Unintended access to FrostReady's private application data.
- Unsafe handling or parsing of imported JSON backups.
- Data loss or integrity failures during SQLite migrations, restore, or destructive actions.
- Notification or PendingIntent behaviour that exposes private household information or permits unintended actions.
- Exported Android component or intent handling weaknesses.
- Unintended network activity or data transmission inconsistent with the offline-first design.
- Build, dependency, signing, or release-pipeline weaknesses affecting authentic FrostReady artifacts.
- Security defects in local reminder scheduling, receiver validation, or state reconciliation.

## Out of Scope / Design Limitations

The following are not automatically vulnerabilities, but may still be reported if there is a concrete security impact:

- The application does **not** implement application-level encryption for its SQLite database.
- User-exported JSON backups are plain-text, unencrypted UTF-8 files. Users choose their destination through Android's Storage Access Framework and control any subsequent sharing.
- The app relies on Android's per-application sandbox and declares android:allowBackup="false"; this is not a claim of protection against a compromised/rooted operating system or a person with unlocked physical access.
- Notification delivery depends on Android OS settings, runtime notification permission, battery policy, and device manufacturer behaviour.
- A missing feature or usability request without a security impact should be filed as a normal issue.

Do not attempt to access another person's data, disrupt services, conduct destructive testing, or test against devices/accounts you do not own or have permission to assess.

## Coordinated Disclosure

Please allow the maintainer a reasonable opportunity to investigate, reproduce, and prepare a fix before public disclosure. We will acknowledge a report when practicable, request only information needed for triage, and coordinate publication timing with the reporter.

There is currently no guaranteed response-time SLA, bug-bounty programme, or promise of compensation. Please obtain written permission before conducting testing beyond the normal use of the public application or repository.

## Security-Relevant Project Design

- No INTERNET permission is declared in the app manifest.
- No account, cloud-sync, advertising, analytics, or telemetry service is part of the documented app architecture.
- User records are held in a private SQLite database (frostready.db, schema V3).
- Android automatic backup is disabled in the manifest and data-extraction rules.
- Notifications use local scheduling and Android notification APIs; exact-alarm permissions are not requested.
- Backup export/import is user-initiated and uses JSON; exported files are not encrypted by FrostReady.
- Production signing credentials are held in GitHub Actions Secrets and must never be committed to the repository.

See [Privacy Data Inventory](docs/PRIVACY_DATA_INVENTORY.md), [Privacy Policy Validation](docs/PRIVACY_POLICY_VALIDATION.md), and [CI/CD Status](docs/CI_CD_STATUS.md) for implementation-specific details.

## Contact

[cyber.litigation.advisor@gmail.com](mailto:cyber.litigation.advisor@gmail.com)  
Project: [ErTapanJatakia/FrostReady](https://github.com/ErTapanJatakia/FrostReady)
