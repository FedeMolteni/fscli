package ch.supsi.fscli.backend.business.filesystem;

import java.util.HashMap;
import java.util.Map;

public class FileSystem {
    private static FileSystem myself;

    // The "Inode Table": maps each unique ID to its corresponding INode object
    private final Map<Integer, INode> inodes;

    private int rootId;
    private int currentDirectoryId; // Track only the ID of the current directory
    private int nextAvailableId;    // Monotonically increasing ID generator

    public static FileSystem getInstance() {
        if (myself == null) {
            myself = new FileSystem();
        }
        return myself;
    }

    private FileSystem() {
        this.inodes = new HashMap<>();
        this.nextAvailableId = 0;

        // Initialize Root Directory
        this.rootId = generateId();
        DirectoryNode root = new DirectoryNode(rootId);
        inodes.put(rootId, root);

        // In Unix-like systems, the root directory references itself for "." and ".."
        root.addChild("..", rootId);

        this.currentDirectoryId = rootId;
    }

    // Factory method to generate unique inode IDs
    private int generateId() {
        return nextAvailableId++;
    }

    public INode getInode(int id) {
        return inodes.get(id);
    }

    public DirectoryNode getCurrentDirectory() {
        return (DirectoryNode) inodes.get(currentDirectoryId);
    }

    /**
     * Creates a new directory and initializes it with "." and ".." entries.
     */
    public DirectoryNode createDirectory(DirectoryNode parent, String name) {
        int newId = generateId();
        DirectoryNode newDir = new DirectoryNode(newId);

        // Standard Unix initialization: ".." points to the parent directory
        newDir.addChild("..", parent.getId());

        // Register the directory in the global inode table and link it to its parent
        inodes.put(newId, newDir);
        linkNode(parent, name, newDir);

        return newDir;
    }

    /**
     * Creates an empty file.
     */
    public FileNode createFile(DirectoryNode parent, String name) {
        int newId = generateId();
        FileNode newFile = new FileNode(newId);

        inodes.put(newId, newFile);
        linkNode(parent, name, newFile);

        return newFile;
    }

    /**
     * Links an existing inode to a name inside a directory (hard link).
     */
    public void linkNode(DirectoryNode directory, String name, INode target) {
        directory.addChild(name, target.getId());
        target.incrementLinkCount();
    }

    /**
     * Removes a name from a directory. If the inode’s link count reaches zero,
     * the inode is removed from the global table (garbage collection).
     */
    public void unlinkNode(DirectoryNode directory, String name) {
        Integer targetId = directory.getChildId(name);
        if (targetId == null) return;

        // 1. Remove the entry from the directory
        directory.removeChild(name);

        // 2. Decrement the target inode’s link count
        INode target = inodes.get(targetId);
        if (target != null) {
            target.decrementLinkCount();

            // 3. Garbage collection: remove inode if no links point to it anymore
            // Note: for directories, ensure they are empty before deleting
            if (target.getLinkCount() <= 0) {
                inodes.remove(targetId);
            }
        }
    }

    /**
     * Creates a hard link (similar to `ln target linkname`).
     * Does NOT allocate a new inode — it only creates an additional name
     * pointing to the existing inode within the current directory.
     */
    public void createHardLink(String linkName, int targetInodeId) {
        DirectoryNode current = getCurrentDirectory();
        current.addChild(linkName, targetInodeId);

        INode target = getInode(targetInodeId);
        target.incrementLinkCount();
    }
}
