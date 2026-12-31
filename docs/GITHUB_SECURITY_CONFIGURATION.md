# GitHub Repository Security Configuration

This document records the repository-side security baseline and the GitHub account/repository controls that must be enabled in the GitHub web settings. Workflow files in this repository cannot switch GitHub-hosted repository security features on by themselves.

## Automated controls committed to the repository

| Control | Repository implementation | Expected operation |
|---|---|---|
| Code scanning | `.github/workflows/codeql.yml` | Kotlin/Java CodeQL on main pushes, pull requests, weekly schedule, and manual dispatch |
| Dependency graph | `.github/workflows/dependency-submission.yml` | Gradle dependency graph submitted on main pushes, weekly schedule, and manual dispatch |
| Dependency review | `.github/workflows/dependency-review.yml` | Pull-request dependency diff gate; fails on High or Critical severity |
| Dependency updates | `.github/dependabot.yml` | Weekly Gradle and GitHub Actions update checks |
| Supply-chain assessment | `.github/workflows/scorecard.yml` | OpenSSF Scorecard on main pushes, pull requests, weekly schedule, and manual dispatch |
| Android assurance | `.github/workflows/android.yml` | Build, unit tests, lint, API 35 instrumentation, release identity/permission/signature checks |

All workflows declare least-privilege permissions at workflow or job scope. The Scorecard checkout disables persisted Git credentials. The release keystore remains in GitHub Actions Secrets and is not written to repository files.

## GitHub-hosted repository controls — enable in Settings

Open **Settings → Advanced Security → Code security and analysis** (GitHub may label this section slightly differently).

Enable the following controls where GitHub makes them available for this public repository:

1. **Dependency graph** — enabled.
2. **Dependabot alerts** — enabled.
3. **Dependabot security updates** — enabled.
4. **Grouped security updates** — enable if offered and review generated PRs before merging.
5. **Secret scanning** — enabled.
6. **Push protection** — enabled for contributors and maintainers.
7. **Private vulnerability reporting** — enabled under the repository Security settings, if available.

Do not add secret-scanning bypasses or broad exclusions. If a real secret is ever committed, revoke/rotate it first; deleting the commit alone is not sufficient.

## Main-branch protection — configure under Settings → Rules → Rulesets

Create an active branch ruleset targeting `main` with these settings:

- Require a pull request before merging.
- Required approvals: **0** for this single-maintainer repository; do not make self-approval a merge blocker.
- Require all conversations to be resolved before merging.
- Require status checks after the new workflows have completed at least once:
  - Android CI: `build`
  - Android CI: `instrumentation`
  - CodeQL: `CodeQL (Kotlin / Java)`
  - Dependency Review: `Review dependency changes`
  - OpenSSF Scorecard: `Scorecard supply-chain assessment`
- Require branches to be up to date before merging if it does not create an impractical queue.
- Block force pushes and branch deletion.
- Do not permit routine bypasses. Keep any emergency bypass limited to repository owner/maintainer and document its use.
- Do not require signed commits unless the maintainer has first established and tested a reliable commit-signing workflow.

The exact check labels shown by GitHub may include job names and workflow names. Select the checks actually reported by successful workflow runs; do not guess their identifiers.

## Operational policy

- Review Dependabot pull requests; do not auto-merge dependency updates into production without CI and compatibility review.
- Keep CodeQL and dependency submission schedules enabled.
- Review Scorecard findings and address practical supply-chain improvements without weakening Android release controls.
- Never commit keystores, signing passwords, API tokens, local backups, household data, or personal records.
- Preserve the app's offline-first boundary: no new INTERNET permission, cloud service, analytics, telemetry, or advertising SDK as part of repository security hardening.
- Do not describe the SQLite database or exported JSON backups as encrypted; the current documented design does not provide application-level database encryption and exported JSON backups are plain text.

## Verification record

Repository workflow and documentation changes are committed separately from GitHub-hosted settings. GitHub security toggles and branch rulesets must be checked in the repository's Settings UI because the connected GitHub integration used for this task does not expose write access to those settings endpoints.

Update this section only after the corresponding GitHub UI state has been verified.
