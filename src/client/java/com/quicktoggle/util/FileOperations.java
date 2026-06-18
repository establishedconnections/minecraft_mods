package com.quicktoggle.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Thread-safe file move utilities used by mod and profile managers.
 */
public final class FileOperations {
    private static final Object FILE_LOCK = new Object();
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "QuickToggle-File-IO");
        thread.setDaemon(true);
        return thread;
    });

    private FileOperations() {
    }

    /**
     * Moves a file asynchronously with global locking to prevent concurrent corruption.
     *
     * @param source      source path
     * @param destination destination path
     * @return future completing when the move succeeds or exceptionally on failure
     */
    public static CompletableFuture<Void> moveAsync(Path source, Path destination) {
        return CompletableFuture.runAsync(() -> {
            try {
                moveSync(source, destination);
            } catch (IOException exception) {
                throw new RuntimeException(exception);
            }
        }, IO_EXECUTOR);
    }

    /**
     * Moves a file synchronously with global locking.
     *
     * @param source      source path
     * @param destination destination path
     * @throws IOException when the move fails
     */
    public static void moveSync(Path source, Path destination) throws IOException {
        synchronized (FILE_LOCK) {
            Files.createDirectories(destination.getParent());
            Files.move(source, destination, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * Ensures a directory exists.
     *
     * @param directory target directory
     * @throws IOException when creation fails
     */
    public static void ensureDirectory(Path directory) throws IOException {
        synchronized (FILE_LOCK) {
            Files.createDirectories(directory);
        }
    }
}
