package ch.supsi.fscli.backend.application.persistence;

import java.io.IOException;

/**
 * Interface for filesystem persistence controller operations.
 */
public interface PersistanceControllerInterface {

    /**
     * Saves the current filesystem to a file.
     *
     * @param filePath the path where to save the filesystem
     * @throws IOException if an I/O error occurs
     */
    void saveFileSystem(String filePath) throws IOException;

    /**
     * Loads a filesystem from a file.
     *
     * @param filePath the path from where to load the filesystem
     * @throws IOException if an I/O error occurs
     */
    void loadFileSystem(String filePath) throws IOException;
}
