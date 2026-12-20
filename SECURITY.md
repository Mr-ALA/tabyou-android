# Security Policy

## Reporting a Vulnerability
Please report security issues privately via GitHub Security Advisories on `Mr-ALA/tabyou-android`.

## Security Principles
- **No telemetry or analytics.**
- **Strict isolation:** Enhanced Tracking Protection (Strict) and Total Cookie Protection (`ACCEPT_FIRST_PARTY_AND_ISOLATE_OTHERS`) are enabled by default in `TabYouApp`.
- **At-rest password vault:** Stored per profile (`passwords.ks.enc` / `passwords_<profileId>.ks.enc`) and encrypted with **Android Keystore AES-256-GCM**. Note: profiles currently share one Keystore alias (`tabyou_password_vault_key`) for backward compatibility; deleting a profile deletes its vault file via `EncryptedPasswordVault.deleteVaultFiles`.
- **Zero-knowledge sync:** Exported backups and WebDAV/Git sync blobs are encrypted client-side with **Argon2id + AES-256-GCM** before leaving the device.
- **HTTPS-only sync credentials:** WebDAV Basic auth and Git PAT sync reject non-HTTPS URLs, embedded URL credentials, and cross-scheme HTTP redirects before sending credentials (`VaultSyncManager.requireHttpsSyncUrl`).

## Automated Security Checks
Configured in [`.github/workflows/security-scan.yml`](.github/workflows/security-scan.yml):
- **Secret scanning (`gitleaks`):** Runs on every push to `main`, every pull request to `main`, weekly (`0 4 * * 1`), and manual dispatch.
- **Dependency graph submission (`gradle/actions/dependency-submission`):** Runs on push to `main`, weekly, and manual dispatch to keep the repository's GitHub dependency graph current for vulnerability alerts.
- **PR dependency review (`actions/dependency-review-action`):** Runs on pull requests to `main` and fails on `high` or `critical` vulnerabilities introduced by dependency changes.

*Note: `android:usesCleartextTraffic="true"` remains enabled in `AndroidManifest.xml` solely so users can browse HTTP websites; sync credentials are enforced as HTTPS-only in application code.*
