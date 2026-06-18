package com.quicktoggle.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.quicktoggle.QuickToggle;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Thread-safe configuration loader and saver for QuickToggle.
 */
public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_DIR = FabricLoader.getInstance().getConfigDir().resolve(QuickToggle.MOD_ID);
    private static final Path CONFIG_FILE = CONFIG_DIR.resolve("config.json");
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "QuickToggle-Config-IO");
        thread.setDaemon(true);
        return thread;
    });

    private static ConfigManager instance;

    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private QuickToggleConfig config = new QuickToggleConfig();

    /**
     * @return shared configuration manager instance
     */
    public static ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }

    /**
     * Loads configuration from disk, falling back to defaults on error.
     */
    public void load() {
        lock.writeLock().lock();
        try {
            if (!Files.exists(CONFIG_FILE)) {
                config = new QuickToggleConfig();
                saveInternal();
                QuickToggle.LOGGER.info("Created default configuration at {}", CONFIG_FILE);
                return;
            }

            try (Reader reader = Files.newBufferedReader(CONFIG_FILE)) {
                QuickToggleConfig loaded = GSON.fromJson(reader, QuickToggleConfig.class);
                config = loaded != null ? loaded : new QuickToggleConfig();
                QuickToggle.LOGGER.info("Loaded configuration from {}", CONFIG_FILE);
            } catch (Exception exception) {
                QuickToggle.LOGGER.error("Failed to load configuration; using defaults", exception);
                config = new QuickToggleConfig();
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * @return current configuration snapshot
     */
    public QuickToggleConfig getConfig() {
        lock.readLock().lock();
        try {
            return config;
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Persists the current configuration asynchronously.
     *
     * @return future completing when save finishes
     */
    public CompletableFuture<Void> saveAsync() {
        return CompletableFuture.runAsync(this::save, IO_EXECUTOR);
    }

    /**
     * Persists the current configuration synchronously.
     */
    public void save() {
        lock.writeLock().lock();
        try {
            saveInternal();
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Updates configuration using the provided mutator and saves.
     *
     * @param mutator function applied to the live config object
     */
    public void update(java.util.function.Consumer<QuickToggleConfig> mutator) {
        lock.writeLock().lock();
        try {
            mutator.accept(config);
            saveInternal();
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * @return configuration directory path
     */
    public Path getConfigDirectory() {
        return CONFIG_DIR;
    }

    private void saveInternal() {
        try {
            Files.createDirectories(CONFIG_DIR);
            try (Writer writer = Files.newBufferedWriter(CONFIG_FILE)) {
                GSON.toJson(config, writer);
            }
            QuickToggle.LOGGER.debug("Saved configuration to {}", CONFIG_FILE);
        } catch (IOException exception) {
            QuickToggle.LOGGER.error("Failed to save configuration", exception);
        }
    }
}
