# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.1.0] - 2026-12-30

### Added
- **JavaFX Task Manager GUI**: Added Login (`123123`), Dashboard project overview, and Kanban task views backed by in-memory `AppData` storage.
- **Native Cross-Platform Distribution**: Added `jlink` + `jpackage` packaging (`packaging/package.ps1`, platform icons) and automated GitHub Releases (`.github/workflows/release.yml`) producing Windows (`.msi`, `.zip`), macOS (`.dmg`), and Linux (`.deb`, `.tar.gz`) packages with SHA-256 checksums.
- **CI Workflow**: Added `.github/workflows/ci.yml` to verify compilation, tests, and `jlink` runtime image creation.

### Changed
- **Java 25 LTS & OpenJFX 25 LTS**: Upgraded the project runtime, Maven compiler target (`<release>25</release>`), and GitHub Actions runners from Java 22 to **Java 25 (LTS)** and **JavaFX 25**.
- **Reverse-Domain Package Migration**: Migrated Maven `groupId` (`com.farrelad`), Java module (`com.farrelad.taskmanager`), Java packages, and FXML controller references to match `farrelad.com`.
