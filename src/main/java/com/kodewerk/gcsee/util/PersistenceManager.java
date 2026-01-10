package com.kodewerk.gcsee.util;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbConfig;
import java.io.FileWriter;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class PersistenceManager {

    private PersistenceManager() {
    }

    @Override
    protected Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
    
    private static Path getConfigBaseDirectory() {
        return Path.of(System.getProperty("user.home"), ".gcsee");
    }

    public static void writePersistenceFile(String filename, Object object) {
        var config = new JsonbConfig();
        config.setProperty(JsonbConfig.FORMATTING, true);
        Jsonb jsonb = JsonbBuilder.create(config);
        try {
            var persistencFile = getConfigBaseDirectory().resolve(filename).toFile();
            persistencFile.getParentFile().mkdirs();
            jsonb.toJson(object, new FileWriter(persistencFile, StandardCharsets.UTF_8));
            jsonb.close();
        } catch (Exception ex) {
            Logger.getLogger(PersistenceManager.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @SuppressWarnings("try")
    public static <T> Optional<T> readPersistenceFile(String filename, Class<T> persistenceClass) {
        try (var jsonb = JsonbBuilder.create()) {
            Path baseDir = getConfigBaseDirectory();
            Files.createDirectories(baseDir);
            Path persistenceFile = baseDir.resolve(filename);

            if (Files.notExists(persistenceFile)) {
                return Optional.empty();
            }

            try (Reader reader
                    = Files.newBufferedReader(persistenceFile, StandardCharsets.UTF_8)) {
                T persistence = jsonb.fromJson(reader, persistenceClass);
                return Optional.of(persistence);
            }
        } catch (Exception ex) {
            Logger.getLogger(PersistenceManager.class.getName())
                    .log(Level.SEVERE, null, ex);
            return Optional.empty();
        }
    }
}
