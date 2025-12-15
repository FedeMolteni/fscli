package ch.supsi.fscli.backend.business.filesystem;

import ch.supsi.fscli.backend.application.filesystem.FileSystemBusinessInterface;
import com.google.inject.Inject;
import com.google.inject.Singleton;

import java.util.List;

@Singleton
public class FileSystem implements FileSystemBusinessInterface {
    private static FileSystem myself;

    // SOLID Refactoring: Components with Single Responsibilities
    private final InodeManager inodeManager;
    private final PathResolver pathResolver;

    private int rootId;
    private int currentDirectoryId; // Track only the ID of the current directory

    /**
     * @deprecated Use dependency injection instead. This method is kept for backward compatibility with tests.
     */
    @Deprecated
    public static FileSystem getInstance() {
        if (myself == null) {
            myself = new FileSystem();
        }
        return myself;
    }

    @Inject
    public FileSystem() {
        // Initialize components
        this.inodeManager = new InodeManager();
        this.pathResolver = new PathResolver(inodeManager, new SimpleStarMatcher());

        // Initialize Root Directory
        this.rootId = inodeManager.generateId();
        DirectoryNode root = new DirectoryNode(rootId);
        inodeManager.addInode(rootId, root);

        // In Unix-like systems, the root directory references itself for "." and ".."
        root.addChild("..", rootId);

        this.currentDirectoryId = rootId;
    }

    // Factory method to generate unique inode IDs
    private int generateId() {
        return inodeManager.generateId();
    }

    public INode getInode(int id) {
        return inodeManager.getInode(id);
    }

    public DirectoryNode getRootDirectory() {
        return (DirectoryNode) inodeManager.getInode(rootId);
    }

    @Override
    public DirectoryNode getRoot() {
        return getRootDirectory();
    }

    @Override
    public DirectoryNode getCurrentDirectory() {
        return (DirectoryNode) inodeManager.getInode(currentDirectoryId);
    }

    /**
     * Sets the current working directory.
     */
    @Override
    public void setCurrentDirectory(DirectoryNode directory) {
        if (directory != null) {
            this.currentDirectoryId = directory.getId();
        }
    }

    /**
     * Creates a new directory and initializes it with "." and ".." entries.
     */
    public DirectoryNode createDirectory(DirectoryNode parent, String name) {
        int newId = inodeManager.generateId();
        DirectoryNode newDir = new DirectoryNode(newId);

        // Standard Unix initialization: ".." points to the parent directory
        newDir.addChild("..", parent.getId());

        // Register the directory in the global inode table and link it to its parent
        inodeManager.addInode(newId, newDir);
        linkNode(parent, name, newDir);

        return newDir;
    }

    /**
     * Creates an empty file.
     */
    public FileNode createFile(DirectoryNode parent, String name) {
        int newId = inodeManager.generateId();
        FileNode newFile = new FileNode(newId);

        inodeManager.addInode(newId, newFile);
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
     * Removes a name from a directory. If the inode's link count reaches zero,
     * the inode is removed from the global table (garbage collection).
     */
    public void unlinkNode(DirectoryNode directory, String name) {
        Integer targetId = directory.getChildId(name);
        if (targetId == null) return;

        // 1. Remove the entry from the directory
        directory.removeChild(name);

        // 2. Decrement the target inode's link count
        INode target = inodeManager.getInode(targetId);
        if (target != null) {
            target.decrementLinkCount();

            // 3. Garbage collection: remove inode if no links point to it anymore
            // Note: for directories, ensure they are empty before deleting
            if (target.getLinkCount() <= 0) {
                inodeManager.removeInode(targetId);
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

    /**
     * Creates a symbolic link node and attaches it to the provided parent directory.
     *
     * @param parent the directory that will contain the link entry
     * @param name name of the link to create
     * @param targetPath the path the link should point to (stored as-is)
     * @return the created LinkNode
     */
    public LinkNode createLink(DirectoryNode parent, String name, String targetPath) {
        int newId = inodeManager.generateId();
        LinkNode linkNode = new LinkNode(newId, targetPath);

        inodeManager.addInode(newId, linkNode);
        linkNode(parent, name, linkNode);

        return linkNode;
    }

    // Small helper class for commands that need to create a node
    public static class ResolvedPath {
        private final DirectoryNode parent;
        private final String name;

        public ResolvedPath(DirectoryNode parent, String name) {
            this.parent = parent;
            this.name = name;
        }

        public DirectoryNode getParent() {
            return parent;
        }

        public String getName() {
            return name;
        }
    }

    /**
     * Represents a resolved path that may include wildcards.
     * Stores the matched node along with its parent directory and entry name.
     */
    public static class PathMatch {
        private final String matchedPath;
        private final DirectoryNode parent;
        private final String name;
        private final INode node;

        public PathMatch(String matchedPath, DirectoryNode parent, String name, INode node) {
            this.matchedPath = matchedPath;
            this.parent = parent;
            this.name = name;
            this.node = node;
        }

        public String getMatchedPath() {
            return matchedPath;
        }

        public DirectoryNode getParent() {
            return parent;
        }

        public String getName() {
            return name;
        }

        public INode getNode() {
            return node;
        }
    }

    /**
     * Resolves a path (absolute or relative) and returns the corresponding INode.
     * If the path is null or empty, it returns the current directory.
     * If the path does not exist, it returns null.
     *
     * SOLID: Delegates to PathResolver (Single Responsibility)
     */
    public INode resolvePath(String path) {
        return pathResolver.resolvePath(path, getCurrentDirectory());
    }

    /**
     * Resolves the "parent" path for creation operations:
     * e.g., "/a/b/c" -> parent = "/a/b", name = "c"
     * Returns null if any intermediate directory does not exist
     * or if the final name is "." or "..".
     *
     * SOLID: Delegates to PathResolver (Single Responsibility)
     */
    public ResolvedPath resolveParentDirectory(String fullPath) {
        return pathResolver.resolveParentDirectory(fullPath, getCurrentDirectory());
    }

    /**
     * Resolves a path that may include the star wildcard.
     * The star matches all entries inside the current directory segment.
     *
     * Examples:
     * - "*" when in /tmp matches every entry in /tmp
     * - "docs/*" matches every entry inside /docs
     *
     * Patterns like "*.txt" are NOT supported by default; the star must be the entire segment.
     * To support glob patterns, inject a different WildcardMatcher implementation.
     *
     * SOLID: Delegates to PathResolver (Single Responsibility + Open/Closed via Strategy)
     */
    public List<PathMatch> resolvePathWithWildcards(String path) {
        return pathResolver.resolvePathWithWildcards(path, getCurrentDirectory());
    }
    
    /**
     * Resets the filesystem to its initial empty state.
     * This is useful for testing and when loading a filesystem from persistence.
     * Clears all inodes and reinitializes with an empty root directory.
     *
     * SOLID: Delegates to InodeManager for storage management
     */
    @Override
    public void reset() {
        inodeManager.clear();

        // Reinitialize Root Directory
        this.rootId = inodeManager.generateId();
        DirectoryNode root = new DirectoryNode(rootId);
        inodeManager.addInode(rootId, root);

        // Root directory references itself for "." and ".."
        root.addChild("..", rootId);

        this.currentDirectoryId = rootId;
    }

    /**
     * Returns the next available ID counter. Used by the mapper during loading.
     *
     * SOLID: Delegates to InodeManager's IdGenerator
     */
    public int getNextAvailableId() {
        return inodeManager.getIdGenerator().getNextAvailableId();
    }

    /**
     * Sets the next available ID counter. Used by the mapper during loading.
     *
     * SOLID: Delegates to InodeManager's IdGenerator
     */
    public void setNextAvailableId(int nextAvailableId) {
        inodeManager.getIdGenerator().setNextAvailableId(nextAvailableId);
    }

    /**
     * Returns the root ID.
     */
    public int getRootId() {
        return rootId;
    }

    /**
     * Directly adds an inode to the table. Used by the mapper during loading.
     *
     * SOLID: Delegates to InodeManager
     */
    public void addInode(int id, INode node) {
        inodeManager.addInode(id, node);
    }
}
