# Creating a Java GUI Desktop App with JavaFX

> [!WARNING]
> Currently, this project is only for displaying projects and tasks based on the stored data. Users still cannot create, update, or delete tasks.

## Login Window
![Login window](docs/img/login-window.png)

## Dashboard Scene with Dynamic View to Display All Projects
![Dashboard scene](docs/img/dashboard-scene.png)

## Dynamic View to Display Tasks
### Tasks - Exercise Routine
![Tasks - Exercise routine](docs/img/tasks-exercise-routine-scene.png)

### Tasks - Software Development
![Tasks - Software development](docs/img/tasks-software-development-scene.png)

---

---

All data used by the app is managed through the [AppData](src/main/java/com/farrelad/taskmanager/storage/AppData.java) class. This includes a `Map<String, Project> projectsData = new HashMap<>();` attribute, where all project data is stored. Any changes made in `AppData` will automatically and dynamically update the view.

## Download & Installation

Pre-built native packages (with a bundled Java runtime — no separate Java installation required) are published on the [GitHub Releases](https://github.com/FarrelAD/Task-Manager-Java-GUI/releases) page:

- **Windows (x64):** Download `.msi` (installer) or `.zip` (portable `.exe`).
- **macOS (Apple Silicon):** Download `.dmg` and drag **Task Manager** to Applications.
- **Linux (x64):** Download `.deb` (Ubuntu/Debian) or `.tar.gz` (portable).

> [!NOTE]
> Releases are currently unsigned. On Windows SmartScreen, click **More info -> Run anyway**; on macOS, right-click the app and choose **Open** on first launch.

## Building & Packaging Locally

Requires **JDK 25 (LTS)** (includes `jpackage`).

```bash
# Run from source
./mvnw javafx:run
```

On Windows, build a native portable `.zip` (and `.msi` if WiX Toolset is installed):

```powershell
.\packaging\package.ps1
```

