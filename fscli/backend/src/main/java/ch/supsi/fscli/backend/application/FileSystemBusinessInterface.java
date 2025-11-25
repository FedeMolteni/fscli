package ch.supsi.fscli.backend.application;

import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;

public interface FileSystemBusinessInterface {
    DirectoryNode getRoot();
    DirectoryNode getCurrentDirectory();
    void setCurrentDirectory(DirectoryNode directory);
    // Altri metodi di business (es. createDirectory, ecc.)
}