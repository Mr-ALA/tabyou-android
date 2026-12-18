# Security Policy

## Reporting a Vulnerability
Please report security issues privately via GitHub Security Advisories on `Mr-ALA/tabyou-android`.

## Security Principles
- **No telemetry or analytics.**
- **Strict isolation:** Enhanced Tracking Protection (Strict) and Total Cookie Protection enabled by default.
- **Zero-knowledge sync (`v0.0.5`):** All exported backups and WebDAV/Git sync blobs are encrypted client-side with **Argon2id + AES-256-GCM** before leaving the device.
- **Automated scanning:** Every push and PR runs secret scanning (`gitleaks`) and dependency checks.
