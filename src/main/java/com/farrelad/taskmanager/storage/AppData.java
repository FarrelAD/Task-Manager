package com.farrelad.taskmanager.storage;

import com.farrelad.taskmanager.models.Project;
import com.farrelad.taskmanager.models.Task;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

public class AppData {
    private static final String PROJECTS_FILE = "projects.dat";
    private static final String RECORD_PROJECT = "PROJECT";
    private static final String RECORD_TASK = "TASK";

    private static Path storageDirectory = Path.of(System.getProperty("user.home"), ".taskmanager");
    private static Map<String, Project> projectsData = new LinkedHashMap<>();

    static {
        initializeData();
    }

    public static void setStorageDirectory(Path directory) {
        storageDirectory = directory;
        initializeData();
    }

    public static Path getStorageDirectory() {
        return storageDirectory;
    }

    public static void initializeData() {
        projectsData = new LinkedHashMap<>();
        Path projectsPath = storageDirectory.resolve(PROJECTS_FILE);
        if (!Files.exists(projectsPath)) {
            return;
        }

        try (BufferedReader reader =
                Files.newBufferedReader(projectsPath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                parseRecordLine(line);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load projects data from " + projectsPath, e);
        }
    }

    private static void parseRecordLine(String line) {
        if (line.isBlank()) {
            return;
        }
        String[] parts = line.split("\\|", -1);
        if (RECORD_PROJECT.equals(parts[0]) && parts.length >= 2) {
            String projectName = decode(parts[1]);
            projectsData.putIfAbsent(projectName, new Project(projectName));
        } else if (RECORD_TASK.equals(parts[0]) && parts.length >= 5) {
            String projectName = decode(parts[1]);
            String taskName = decode(parts[2]);
            String description = decode(parts[3]);
            String status = decode(parts[4]);
            String dueDate = parts.length >= 6 ? decode(parts[5]) : "";
            Project project = projectsData.computeIfAbsent(projectName, Project::new);
            project.addTask(new Task(taskName, description, status, dueDate));
        }
    }

    public static void saveData() {
        try {
            Files.createDirectories(storageDirectory);
            Path projectsPath = storageDirectory.resolve(PROJECTS_FILE);
            try (BufferedWriter writer =
                    Files.newBufferedWriter(projectsPath, StandardCharsets.UTF_8)) {
                for (Project project : projectsData.values()) {
                    writer.write(RECORD_PROJECT + "|" + encode(project.getProjectName()));
                    writer.newLine();
                    for (Task task : project.getTasks()) {
                        writer.write(
                                RECORD_TASK
                                        + "|"
                                        + encode(project.getProjectName())
                                        + "|"
                                        + encode(task.getName())
                                        + "|"
                                        + encode(task.getDescription())
                                        + "|"
                                        + encode(task.getStatus())
                                        + "|"
                                        + encode(task.getDueDate()));
                        writer.newLine();
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to save projects data", e);
        }
    }

    public static Map<String, Project> getProjectsData() {
        return projectsData;
    }

    public static ArrayList<Task> getTasksData(String projectName) {
        if (projectName == null || !projectsData.containsKey(projectName)) {
            return new ArrayList<>();
        }
        return projectsData.get(projectName).getTasks();
    }

    public static boolean createNewProject(String projectName) {
        if (projectName == null || projectName.isBlank()) {
            return false;
        }
        String trimmed = projectName.trim();
        if (projectsData.containsKey(trimmed)) {
            return false;
        }
        projectsData.put(trimmed, new Project(trimmed));
        saveData();
        return true;
    }

    public static boolean updateProject(String oldName, String newName) {
        if (oldName == null
                || newName == null
                || newName.isBlank()
                || !projectsData.containsKey(oldName)) {
            return false;
        }
        String trimmedNew = newName.trim();
        if (!oldName.equals(trimmedNew) && projectsData.containsKey(trimmedNew)) {
            return false;
        }
        Project project = projectsData.remove(oldName);
        project.setProjectName(trimmedNew);
        projectsData.put(trimmedNew, project);
        saveData();
        return true;
    }

    public static boolean deleteProject(String projectName) {
        if (projectName == null || projectsData.remove(projectName) == null) {
            return false;
        }
        saveData();
        return true;
    }

    public static boolean createNewTask(String projectName, Task task) {
        if (projectName == null || task == null || !projectsData.containsKey(projectName)) {
            return false;
        }
        projectsData.get(projectName).addTask(task);
        saveData();
        return true;
    }

    public static boolean updateTask(
            String projectName,
            Task task,
            String newName,
            String newDescription,
            String newStatus) {
        return updateTask(projectName, task, newName, newDescription, newStatus, null);
    }

    public static boolean updateTask(
            String projectName,
            Task task,
            String newName,
            String newDescription,
            String newStatus,
            String newDueDate) {
        if (projectName == null || task == null || !projectsData.containsKey(projectName)) {
            return false;
        }
        if (newName != null && !newName.isBlank()) {
            task.setName(newName.trim());
        }
        if (newDescription != null) {
            task.setDescription(newDescription.trim());
        }
        if (newStatus != null && !newStatus.isBlank()) {
            task.setStatus(newStatus);
        }
        if (newDueDate != null) {
            task.setDueDate(newDueDate.trim());
        }
        saveData();
        return true;
    }

    public static boolean deleteTask(String projectName, Task task) {
        if (projectName == null || task == null || !projectsData.containsKey(projectName)) {
            return false;
        }
        boolean removed = projectsData.get(projectName).getTasks().remove(task);
        if (removed) {
            saveData();
        }
        return removed;
    }

    private static String encode(String value) {
        String safe = value == null ? "" : value;
        return Base64.getEncoder().encodeToString(safe.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String encoded) {
        return new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);
    }
}
