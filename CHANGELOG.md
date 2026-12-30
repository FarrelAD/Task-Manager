# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.0.2] - 2026-12-30

### Changed
- **Download Size Optimization**: Removed `jlink` `<compress>2</compress>` from `pom.xml` to avoid double-compression with `.zip`/`.msi`/`.dmg`/`.deb` installers, restoring smaller downloadable release packages (**~25–32 MB**).

## [1.0.1] - 2026-12-30

### Changed
- **Distribution Size Optimization**: Enabled `jlink` ZIP compression (`<compress>2</compress>`) in `pom.xml` and removed unused `requires java.desktop;` from `module-info.java` (keeping `java.desktop` scoped to tests), reducing the installed Windows app image from ~127 MB to ~56.7 MB (~55% smaller).

## [1.0.0] - 2026-12-30

### Added
- **Flat Two-Tone Monochrome UI**: Redesigned the entire interface in a flat black, dark-grey, and white aesthetic using modular stylesheets (`tokens.css`, `controls.css`, `shell.css`, `modals.css`, `dashboard.css`, `views.css`) with centralized JavaFX looked-up color tokens.
- **Custom Borderless Window Chrome & Flat Modals**: Replaced native OS window frames and JavaFX `Alert`/`Dialog` popups with `WindowHelper` (`StageStyle.UNDECORATED`, custom title bar, drag, maximize/restore, edge resize) and `ModalHelper` (`StageStyle.TRANSPARENT`).
- **Local Persistence & Full CRUD**: Added file-backed persistence (`~/.taskmanager/projects.dat`) via `AppData` for creating, renaming, updating, and deleting projects and tasks (with optional due dates).
- **Dashboard Overview**: Added live project search, a summary banner with completion rate, a mini-calendar widget, and a task status breakdown card.
- **Kanban Quick Actions**: Added drag-and-drop between columns, one-click `‹` / `›` quick-move buttons, and right-click context menus.
- **All Tasks & Calendar Views**: Added a unified searchable/filterable task list (`All Tasks`) and a monthly `Calendar` grid with a selected-day detail panel.
- **Desktop Navigation History**: Added `NavigationHelper` with `←` / `→` title-bar history buttons, `Alt+Left` / `Alt+Right` shortcuts, Kanban breadcrumbs, and clickable project links.
- **Automated UI Testing**: Added a TestFX (`4.0.18`) UI test suite (`TaskManagerUiTest`) with PNG screenshot capture and `xvfb-run` CI support.

### Changed
- **Streamlined Navigation**: Focused the sidebar on `Dashboard`, `All Tasks`, and `Calendar`.

### Removed
- **PIN Login & Placeholder Tabs**: Removed the PIN login flow and unimplemented `Settings` and `Account` placeholders.

## [0.1.0] - 2026-12-30

### Added
- **JavaFX Task Manager GUI**: Added Login (`123123`), Dashboard project overview, and Kanban task views backed by in-memory `AppData` storage.
- **Native Cross-Platform Distribution**: Added `jlink` + `jpackage` packaging (`packaging/package.ps1`, platform icons) and automated GitHub Releases (`.github/workflows/release.yml`) producing Windows (`.msi`, `.zip`), macOS (`.dmg`), and Linux (`.deb`, `.tar.gz`) packages with SHA-256 checksums.
- **CI Workflow**: Added `.github/workflows/ci.yml` to verify compilation, tests, and `jlink` runtime image creation.

### Changed
- **Java 25 LTS & OpenJFX 25 LTS**: Upgraded the project runtime, Maven compiler target (`<release>25</release>`), and GitHub Actions runners from Java 22 to **Java 25 (LTS)** and **JavaFX 25**.
- **Reverse-Domain Package Migration**: Migrated Maven `groupId` (`com.farrelad`), Java module (`com.farrelad.taskmanager`), Java packages, and FXML controller references to match `farrelad.com`.
