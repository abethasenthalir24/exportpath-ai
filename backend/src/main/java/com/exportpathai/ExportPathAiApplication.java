package com.exportpathai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.nio.file.Files;
import java.nio.file.Path;

@SpringBootApplication
public class ExportPathAiApplication {

    public static void main(String[] args) {
        ensureDatabaseDirectoryExists();
        SpringApplication.run(ExportPathAiApplication.class, args);
    }

    private static void ensureDatabaseDirectoryExists() {
        String dbPath = System.getenv().getOrDefault("SQLITE_DB_PATH", "./data/exportpath.db");
        Path parent = Path.of(dbPath).toAbsolutePath().getParent();
        if (parent != null) {
            try {
                Files.createDirectories(parent);
            } catch (Exception ex) {
                throw new IllegalStateException("Failed to create SQLite database directory: " + parent, ex);
            }
        }
    }
}
