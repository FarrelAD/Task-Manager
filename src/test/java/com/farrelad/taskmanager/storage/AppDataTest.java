package com.farrelad.taskmanager.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.farrelad.taskmanager.models.Task;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AppDataTest {

    @TempDir Path tempDir;

    @BeforeEach
    void setUp() {
        AppData.setStorageDirectory(tempDir);
    }

    @Test
    void freshInstallStartsEmptyWithNoDummyData() {
        assertTrue(AppData.getProjectsData().isEmpty());
        assertTrue(AppData.getTasksData("Software Development").isEmpty());
        assertTrue(AppData.getTasksData(null).isEmpty());
        assertFalse(AppData.hasConfiguredPin());
    }

    @Test
    void projectCrudPersistsAcrossReload() {
        assertFalse(AppData.createNewProject("   "));
        assertTrue(AppData.createNewProject("Work"));
        assertFalse(AppData.createNewProject("Work"));

        assertTrue(AppData.updateProject("Work", "Work Projects"));
        assertFalse(AppData.getProjectsData().containsKey("Work"));
        assertTrue(AppData.getProjectsData().containsKey("Work Projects"));

        AppData.initializeData();
        assertEquals(1, AppData.getProjectsData().size());
        assertTrue(AppData.getProjectsData().containsKey("Work Projects"));

        assertTrue(AppData.deleteProject("Work Projects"));
        AppData.initializeData();
        assertTrue(AppData.getProjectsData().isEmpty());
    }

    @Test
    void taskCrudPersistsAcrossReload() {
        assertTrue(AppData.createNewProject("Personal"));
        Task task = new Task("Buy Groceries", "Milk|Eggs\nBread", "To Do");
        assertTrue(AppData.createNewTask("Personal", task));

        AppData.initializeData();
        List<Task> reloaded = AppData.getTasksData("Personal");
        assertEquals(1, reloaded.size());
        assertEquals("Buy Groceries", reloaded.get(0).getName());
        assertEquals("Milk|Eggs\nBread", reloaded.get(0).getDescription());
        assertEquals("To Do", reloaded.get(0).getStatus());

        assertTrue(
                AppData.updateTask(
                        "Personal",
                        reloaded.get(0),
                        "Buy Organic Groceries",
                        "Milk & Eggs",
                        "In Progress"));
        AppData.initializeData();
        Task updated = AppData.getTasksData("Personal").get(0);
        assertEquals("Buy Organic Groceries", updated.getName());
        assertEquals("Milk & Eggs", updated.getDescription());
        assertEquals("In Progress", updated.getStatus());

        assertTrue(AppData.deleteTask("Personal", updated));
        AppData.initializeData();
        assertTrue(AppData.getTasksData("Personal").isEmpty());
    }

    @Test
    void pinConfigurationAndVerificationPersists() {
        assertFalse(AppData.configurePin("12345"));
        assertFalse(AppData.configurePin("abcdef"));
        assertTrue(AppData.configurePin("654321"));
        assertTrue(AppData.hasConfiguredPin());

        assertTrue(AppData.verifyPin("654321"));
        assertFalse(AppData.verifyPin("123123"));
    }
}
