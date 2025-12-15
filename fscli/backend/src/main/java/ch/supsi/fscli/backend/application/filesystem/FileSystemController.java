package ch.supsi.fscli.backend.application.filesystem;

import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import com.google.inject.Inject;
import com.google.inject.Singleton;

/**
 * Application layer controller for FileSystem operations.
 * Provides a facade for the frontend to interact with the filesystem
 * without directly accessing the business layer.
 */
@Singleton
public class FileSystemController {

    private final FileSystem fileSystem;

    @Inject
    public FileSystemController(FileSystem fileSystem) {
        this.fileSystem = fileSystem;
    }

    /**
     * Resets the filesystem to its initial state (empty root directory).
     * This is used when creating a new filesystem.
     */
    public void resetFileSystem() {
        fileSystem.reset();
    }
}
