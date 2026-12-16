package dev.ultimatelarp.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class ModuleCatalog {
    private static final String RESOURCE = "/ultimate_larp/modules.tsv";

    private ModuleCatalog() {}

    public static List<ModuleDefinition> load() throws IOException {
        InputStream stream = ModuleCatalog.class.getResourceAsStream(RESOURCE);
        if (stream == null) {
            throw new IOException("Missing module catalogue resource: " + RESOURCE);
        }

        List<ModuleDefinition> modules = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            boolean header = true;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (header) {
                    header = false;
                    continue;
                }
                if (line.isBlank()) continue;
                String[] fields = line.split("\t", -1);
                if (fields.length != 8) {
                    throw new IOException("Invalid module catalogue row at line " + lineNumber + ": expected 8 fields, found " + fields.length);
                }
                modules.add(new ModuleDefinition(fields[0], fields[1], fields[2], fields[3], fields[4], fields[5], fields[6], fields[7]));
            }
        }
        return List.copyOf(modules);
    }
}
