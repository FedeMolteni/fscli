package ch.supsi.fscli.backend.application.filesystem;

import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;

public interface FileSystemBusinessInterface {
    DirectoryNode getRoot();
    DirectoryNode getCurrentDirectory();
    void setCurrentDirectory(DirectoryNode directory);

    /**
     * Resets the filesystem to its initial state.
     */
    void reset();
}