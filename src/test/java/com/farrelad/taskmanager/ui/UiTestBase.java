package com.farrelad.taskmanager.ui;

import com.farrelad.taskmanager.Main;
import com.farrelad.taskmanager.storage.AppData;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import javafx.stage.Window;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

/** Base class for TestFX UI tests with isolated storage and PNG screenshot capture. */
public abstract class UiTestBase extends ApplicationTest {
    private static final Path SCREENSHOT_DIR = Path.of("target", "ui-screenshots");

    @TempDir Path tempDir;

    protected Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        this.primaryStage = stage;
        AppData.setStorageDirectory(tempDir);
        new Main().start(stage);
        stage.toFront();
        stage.requestFocus();
    }

    @BeforeEach
    void waitForFxReady() {
        WaitForAsyncUtils.waitForFxEvents();
        sleep(350);
    }

    /** Waits until a node matching the given query appears in any showing window. */
    protected void waitForNode(String query) {
        WaitForAsyncUtils.waitForFxEvents();
        try {
            WaitForAsyncUtils.waitFor(
                    5, TimeUnit.SECONDS, () -> lookup(query).tryQuery().isPresent());
        } catch (TimeoutException e) {
            throw new IllegalStateException("Timed out waiting for node: " + query, e);
        }
    }

    /** Captures a PNG screenshot of the active showing window to target/ui-screenshots/. */
    protected void captureScreenshot(String fileName) {
        WaitForAsyncUtils.waitForFxEvents();
        CountDownLatch latch = new CountDownLatch(1);
        final WritableImage[] holder = new WritableImage[1];

        Platform.runLater(
                () -> {
                    try {
                        Scene targetScene = resolveActiveScene();
                        if (targetScene != null) {
                            holder[0] = targetScene.snapshot(null);
                        }
                    } finally {
                        latch.countDown();
                    }
                });

        try {
            if (!latch.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Timed out waiting for JavaFX snapshot");
            }
            WritableImage fxImage = holder[0];
            if (fxImage == null) {
                return;
            }
            Files.createDirectories(SCREENSHOT_DIR);
            BufferedImage buffered = toBufferedImage(fxImage);
            ImageIO.write(buffered, "png", SCREENSHOT_DIR.resolve(fileName).toFile());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while capturing screenshot", e);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write screenshot " + fileName, e);
        }
    }

    private Scene resolveActiveScene() {
        Window topWindow =
                Window.getWindows().stream()
                        .filter(Window::isShowing)
                        .reduce((first, second) -> second)
                        .orElse(primaryStage);
        return topWindow != null ? topWindow.getScene() : null;
    }

    private static BufferedImage toBufferedImage(WritableImage fxImage) {
        int width = (int) fxImage.getWidth();
        int height = (int) fxImage.getHeight();
        BufferedImage buffered = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        PixelReader reader = fxImage.getPixelReader();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                buffered.setRGB(x, y, reader.getArgb(x, y));
            }
        }
        return buffered;
    }
}
