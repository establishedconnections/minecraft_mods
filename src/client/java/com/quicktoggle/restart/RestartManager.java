package com.quicktoggle.restart;

import com.quicktoggle.QuickToggle;
import com.quicktoggle.config.ConfigManager;
import com.quicktoggle.config.QuickToggleConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tracks pending mod changes and performs graceful game restarts when requested.
 */
public final class RestartManager {
    private static RestartManager instance;

    private final AtomicBoolean restartRequired = new AtomicBoolean(false);
    private final Path pendingFlag = FabricLoader.getInstance().getConfigDir()
            .resolve(QuickToggle.MOD_ID)
            .resolve(".restart_pending");

    /**
     * @return shared restart manager
     */
    public static RestartManager getInstance() {
        if (instance == null) {
            instance = new RestartManager();
        }
        return instance;
    }

    /**
     * Marks that mod filesystem changes require a restart.
     */
    public void markRestartRequired() {
        restartRequired.set(true);
        try {
            Files.createDirectories(pendingFlag.getParent());
            Files.writeString(pendingFlag, "pending");
        } catch (IOException exception) {
            QuickToggle.LOGGER.warn("Failed to write restart pending flag", exception);
        }
        QuickToggle.LOGGER.info("Restart required due to mod changes");
    }

    /**
     * Clears restart state after a successful restart cycle.
     */
    public void clearRestartRequired() {
        restartRequired.set(false);
        try {
            Files.deleteIfExists(pendingFlag);
        } catch (IOException exception) {
            QuickToggle.LOGGER.warn("Failed to delete restart pending flag", exception);
        }
    }

    /**
     * @return whether mod changes are pending application via restart
     */
    public boolean isRestartRequired() {
        return restartRequired.get() || Files.exists(pendingFlag);
    }

    /**
     * Attempts to restart Minecraft based on user restart behavior preference.
     *
     * @return result describing outcome
     */
    public RestartResult applyAndRestart() {
        QuickToggleConfig.RestartBehavior behavior = ConfigManager.getInstance().getConfig().getRestartBehavior();
        QuickToggle.LOGGER.info("Applying restart with behavior {}", behavior);

        if (behavior == QuickToggleConfig.RestartBehavior.MANUAL) {
            return RestartResult.manualInstructions();
        }

        RestartResult result = attemptAutomaticRestart();
        if (result.successful()) {
            clearRestartRequired();
            return result;
        }

        QuickToggle.LOGGER.warn("Automatic restart failed: {}", result.message().getString());
        if (behavior == QuickToggleConfig.RestartBehavior.ASK) {
            return RestartResult.failed(Component.translatable("screen.quicktoggle.restart_failed"));
        }
        return RestartResult.manualInstructions();
    }

    private RestartResult attemptAutomaticRestart() {
        try {
            String javaHome = System.getProperty("java.home");
            Path javaBin = Path.of(javaHome, "bin", isWindows() ? "java.exe" : "java");

            List<String> command = new ArrayList<>();
            command.add(javaBin.toString());
            command.addAll(ManagementFactory.getRuntimeMXBean().getInputArguments());
            command.add("-Dfabric.gameDir=" + FabricLoader.getInstance().getGameDir());

            String classPath = System.getProperty("java.class.path");
            if (classPath != null && !classPath.isBlank()) {
                command.add("-cp");
                command.add(classPath);
            }

            command.add(resolveMainClass());

            ProcessBuilder builder = new ProcessBuilder(command);
            builder.inheritIO();
            builder.directory(FabricLoader.getInstance().getGameDir().toFile());
            builder.start();

            Minecraft.getInstance().stop();
            return RestartResult.success();
        } catch (Exception exception) {
            QuickToggle.LOGGER.error("Automatic restart failed", exception);
            return RestartResult.failed(Component.translatable("screen.quicktoggle.restart_failed"));
        }
    }

    private static String resolveMainClass() {
        String command = System.getProperty("sun.java.command", "");
        if (!command.isBlank()) {
            String[] parts = command.split(" ");
            if (parts.length > 0 && parts[0].contains(".")) {
                return parts[0];
            }
        }
        return "net.fabricmc.loader.impl.launch.knot.KnotClient";
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }

    /**
     * Outcome of a restart attempt.
     *
     * @param successful whether restart was initiated
     * @param message user-facing message
     */
    public record RestartResult(boolean successful, Component message) {
        public static RestartResult success() {
            return new RestartResult(true, Component.empty());
        }

        public static RestartResult failed(Component message) {
            return new RestartResult(false, message);
        }

        public static RestartResult manualInstructions() {
            return new RestartResult(false, Component.translatable("screen.quicktoggle.restart_instructions"));
        }
    }
}
