# TaskUP — Minimalist JavaFX Task Manager

A flat, two-tone monochrome desktop task manager built with **Java 25 (LTS)** and **JavaFX 25**, featuring local persistence, Kanban boards, a unified task list, and a monthly calendar view.

## Features

- **Minimalist Two-Tone Monochrome UI**: Flat black, dark-grey, and white design with custom borderless window chrome, custom flat modals, and modular CSS design tokens (`src/main/resources/styles/`).
- **Dashboard**: Live project search, completion summary banner, project cards with progress bars, a mini-calendar widget, and a task breakdown panel.
- **Kanban Board**: Manage tasks across `To-Do`, `In Progress`, and `Done` with drag-and-drop, one-click `‹` / `›` quick-move buttons, and right-click context menus.
- **All Tasks**: Search and filter tasks across all projects by status (`All`, `To Do`, `In Progress`, `Done`) with clickable project badges.
- **Calendar**: Monthly calendar grid highlighting scheduled tasks by optional due date, with a selected-day detail panel.
- **Desktop Navigation**: Global `←` / `→` history buttons in the title bar (`Alt+Left` / `Alt+Right`) and clickable Kanban breadcrumbs.
- **Local Persistence**: Projects and tasks are stored locally in `~/.taskmanager/projects.dat` via [AppData](src/main/java/com/farrelad/taskmanager/storage/AppData.java).

## Screenshots

### Dashboard
![Dashboard](docs/img/dashboard-scene.png)

### Kanban Board
![Kanban Board](docs/img/kanban-scene.png)

### All Tasks
![All Tasks](docs/img/all-tasks-scene.png)

### Calendar
![Calendar](docs/img/calendar-scene.png)

## Download & Installation

Pre-built native packages (with a bundled Java runtime — no separate Java installation required) are published on the [GitHub Releases](https://github.com/FarrelAD/Task-Manager-Java-GUI/releases) page:

- **Windows (x64):** Download `.msi` (installer) or `.zip` (portable `.exe`).
- **macOS (Apple Silicon):** Download `.dmg` and drag **Task Manager** to Applications.
- **Linux (x64):** Download `.deb` (Ubuntu/Debian) or `.tar.gz` (portable).

> [!NOTE]
> Releases are currently unsigned. On Windows SmartScreen, click **More info -> Run anyway**; on macOS, right-click the app and choose **Open** on first launch.

## Building, Testing & Packaging Locally

Requires **JDK 25 (LTS)** (includes `jpackage`).

```bash
# Run from source
./mvnw javafx:run

# Run unit tests, TestFX UI tests, and static checks (Spotless, Checkstyle, PMD, SpotBugs)
./mvnw verify
```

On Windows, build a native portable `.zip` (and `.msi` if WiX Toolset is installed):

```powershell
.\packaging\package.ps1
```
