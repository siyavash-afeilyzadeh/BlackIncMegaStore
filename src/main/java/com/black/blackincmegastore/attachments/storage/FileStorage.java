package com.black.blackincmegastore.attachments.storage;

import jakarta.enterprise.context.ApplicationScoped;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * Handles physical storage and retrieval of attachment files.
 */
@ApplicationScoped
public class FileStorage {

    // Directory used to store uploaded files.
    private Path directory;

    /**
     * Initializes storage using the configured or default directory.
     */
    public FileStorage() {
        this(defaultDirectory());
    }

    /**
     * Initializes storage with a custom directory.
     *
     * @param directory file storage directory
     */
    public FileStorage(Path directory) {
        this.directory = directory;
    }

    /**
     * Saves the provided content using a generated file name.
     *
     * @param content uploaded file stream
     * @return generated file name and stored size
     */
    public StoredFile save(InputStream content) {
        String name = UUID.randomUUID().toString();
        try {
            Files.createDirectories(directory);
            long size = Files.copy(content, directory.resolve(name));
            return new StoredFile(name, size);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save file " + name, e);
        }
    }

    /**
     * Opens a previously stored file.
     *
     * @param name internal stored file name
     * @return file content stream
     */
    public InputStream open(String name) {
        try {
            return Files.newInputStream(directory.resolve(name));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read file " + name, e);
        }
    }

    /**
     * Resolves the storage directory from system configuration.
     */
    private static Path defaultDirectory() {
        String configured = System.getProperty("STORE_UPLOAD_DIR", System.getenv("STORE_UPLOAD_DIR"));

        if (configured != null && !configured.isBlank()) {
            return Path.of(configured);
        }

        return Path.of(System.getProperty("user.home"), "mft-store", "uploads");
    }

    /**
     * Holds the generated file name and its size.
     */
    public record StoredFile(
            String name, // Internal file name
            long size    // Stored file size in bytes
    ) {
    }
}