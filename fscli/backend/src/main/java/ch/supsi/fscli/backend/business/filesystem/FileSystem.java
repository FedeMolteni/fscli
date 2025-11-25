package ch.supsi.fscli.backend.business.filesystem;

import ch.supsi.fscli.backend.application.FileSystemBusinessInterface;

public class FileSystem implements FileSystemBusinessInterface {

    private static FileSystem myself;

    private final DirectoryNode root;
    private DirectoryNode currentDirectory;

    protected FileSystem() {
        // Initialize the root with inode 0 (or some other arbitrary id)
        this.root = new DirectoryNode("/", 0);
        this.currentDirectory = this.root;
    }

    public static FileSystem getInstance() {
        if (myself == null) {
            myself = new FileSystem();
        }
        return myself;
    }

    @Override
    public DirectoryNode getRoot() {
        return root;
    }

    @Override
    public DirectoryNode getCurrentDirectory() {
        return currentDirectory;
    }

    @Override
    public void setCurrentDirectory(DirectoryNode directory) {
        if (directory != null) {
            this.currentDirectory = directory;
        }
    }
}