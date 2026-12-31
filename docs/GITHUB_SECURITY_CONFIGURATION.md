# GitHub Repository Security Configuration

This document records the repository-side security baseline and the GitHub account/repository controls that must be enabled in GitHub settings. Workflow files in this repository cannot switch GitHub-hosted repository security features on by themselves.

## Automated controls committed to the repository

| Control | Repository implementation | Expected operation |
|---|---|---|
| Code scanning | `.github/workflows/codeql.yml` | Kotlin/Java CodeQL on main pushes, pull requests, weekly schedule, and manual dispatch |
| Dependency graph | `.github/workflows/dependency-submission.yml` | Gradle dependency graph submitted on main pushes, weekly schedule, and manual dispatch |
| Dependency review | `.github/workflows/dependency-review.yml` | Pull-request dependency diff gate; fails on High or Critical severity |
| Dependency updates | `.github/dependabot.yml` | Weekly Gradle and GitHub Actions update checks |
| Supply-chain assessment | `.github/workflows/scorecard.yml` | OpenSSF Scorecard on main pushes, pull requests, weekly schedule, and manual dispatch |
| Android assurance | `.github/workflows/android.yml` | Build, unit tests, lint, API 35 instrumentation, release identity/permission/signature checks |

All workflows declare least-privilege permissions at workflow or job scope. The Scorecard checkout disables persisted Git credentials. The release keystore remains in GitHub Actions Secrets and is not written to repository files. All third-party GitHub Actions in the active workflows are pinned to verified full commit SHAs; version comments are retained to support controlled updates.

## GitHub-hosted repository controls

The following settings have been confirmed by the repository owner in GitHub settings:

- Private vulnerability reporting — enabled.
- Secret scanning — enabled.
- Push protection — enabled.
- Malware alerts — enabled.
- Dependabot auto-triage preset for dismissing low-impact development-scoped alerts — disabled.
- Dependabot malware-alert dismissal preset — disabled.

The repository security documentation and the committed workflows also rely on the following controls being enabled where available: dependency graph, Dependabot alerts, Dependabot security updates, and grouped security updates. Do not infer their toggle states from workflow success; verify them in **Settings → Advanced Security → Code security and analysis**.

Do not add secret-scanning bypasses or broad exclusions. If a real secret is ever committed, revoke/rotate it first; deleting the commit alone is not sufficient.

## Main-branch protection — verified active ruleset

The active ruleset is **FrostReady - Protect main** (ruleset ID `31001906`), targeting `refs/heads/main`. Its verified configuration is:

- Require a pull request before merging.
- Required approvals: **0**, suitable for this single-maintainer repository.
- Require all conversation threads to be resolved.
- Required status checks:
  - Android CI: `build`
  - Android CI: `instrumentation`
  - CodeQL: `CodeQL (Kotlin / Java)`
  - OpenSSF Scorecard: `Scorecard supply-chain assessment`
- Strict up-to-date requirement: **off**.
- Block force pushes and branch deletion.
- No bypass actors.

The Dependency Review workflow has now completed successfully on PR #33, but its `Review dependency changes` check is **not yet part of the active ruleset's required-check list**. Consider adding it to the ruleset in GitHub Settings → Rules → Rulesets after confirming the check appears in the successful run. This is a settings-side action; it cannot be enabled by changing a workflow file.

The ruleset, rather than the legacy branch-protection endpoint, is the active protection mechanism. Do not configure routine bypasses. Keep any emergency exception tightly controlled and document its use.

## Operational policy

- Review Dependabot pull requests; do not auto-merge dependency updates into production without CI and compatibility review.
- Keep CodeQL and dependency submission schedules enabled.
- Review Scorecard findings and address practical supply-chain improvements without weakening Android release controls.
- Never commit keystores, signing passwords, API tokens, local backups, household data, or personal records.
- Preserve the app's offline-first boundary: no new INTERNET permission, cloud service, analytics, telemetry, or advertising SDK as part of repository security hardening.
- Do not describe the SQLite database or exported JSON backups as encrypted; the current documented design does not provide application-level database encryption and exported JSON backups are plain text.

## Verification record

Workflow files and repository documentation are committed separately from GitHub-hosted settings. Settings-side controls must be verified in the repository's Settings UI or through an authorized settings API. Update this section only after the corresponding state has been verified.

Latest verified main commit after full-SHA action pinning: `e17c800368add9d5c902ba8337abe425f935d547`. On that commit, Android CI (build and instrumentation), CodeQL, OpenSSF Scorecard, and Dependency Graph Submission all completed successfully. PR #33 also passed Dependency Review before merge.
