package dev.ultimatelarp.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Per-edition persistent module state and simple string settings. */
public final class ModuleStateStore {
    private final Path file;
    private final Properties properties = new Properties();

    public ModuleStateStore(Path file) { this.file = file; }

    public synchronized void load() throws IOException {
        if (Files.isRegularFile(file)) {
            try (InputStream input = Files.newInputStream(file)) { properties.load(input); }
        }
    }

    public synchronized boolean isEnabled(String moduleId) {
        return Boolean.parseBoolean(properties.getProperty("module." + moduleId + ".enabled", "false"));
    }

    public synchronized void setEnabled(String moduleId, boolean enabled) {
        properties.setProperty("module." + moduleId + ".enabled", Boolean.toString(enabled));
    }

    public synchronized String getSetting(String moduleId, String setting, String fallback) {
        return properties.getProperty("setting." + moduleId + "." + setting, fallback);
    }

    public synchronized void setSetting(String moduleId, String setting, String value) {
        properties.setProperty("setting." + moduleId + "." + setting, value);
    }

    public synchronized void save() throws IOException {
        Files.createDirectories(file.getParent());
        Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
        try (OutputStream output = Files.newOutputStream(temporary)) {
            properties.store(output, "VOID CLIENT module states and settings");
        }
        try {
            Files.move(temporary, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE);
        } catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
            Files.move(temporary, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
