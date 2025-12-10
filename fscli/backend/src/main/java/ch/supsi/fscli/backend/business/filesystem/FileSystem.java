package ch.supsi.fscli.backend.business.filesystem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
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

    public DirectoryNode getRootDirectory() {
        return (DirectoryNode) inodes.get(rootId);
    }

    public DirectoryNode getCurrentDirectory() {
        return (DirectoryNode) inodes.get(currentDirectoryId);
    }

    /**
     * Sets the current working directory.
     */
    public void setCurrentDirectory(DirectoryNode directory) {
        if (directory != null) {
            this.currentDirectoryId = directory.getId();
        }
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

    /**
     * Creates a symbolic link node and attaches it to the provided parent directory.
     *
     * @param parent the directory that will contain the link entry
     * @param name name of the link to create
     * @param targetPath the path the link should point to (stored as-is)
     * @return the created LinkNode
     */
    public LinkNode createLink(DirectoryNode parent, String name, String targetPath) {
        int newId = generateId();
        LinkNode linkNode = new LinkNode(newId, targetPath);

        inodes.put(newId, linkNode);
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
     */
    public INode resolvePath(String path) {
        if (path == null || path.isEmpty()) {
            return getCurrentDirectory();
        }

        // Special case for root "/"
        if ("/".equals(path)) {
            return getRootDirectory();
        }

        boolean isAbsolute = path.startsWith("/");
        DirectoryNode current = isAbsolute ? getRootDirectory() : getCurrentDirectory();

        // Splits the path into segments, ignoring empty segments (for // or trailing /)
        String[] segments = Arrays.stream(path.split("/"))
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);

        INode currentNode = current;

        for (String segment : segments) {
            if (".".equals(segment)) {
                // stay in the current directory
                continue;
            }

            if ("..".equals(segment)) {
                if (!(currentNode instanceof DirectoryNode)) {
                    return null;
                }
                DirectoryNode dir = (DirectoryNode) currentNode;
                Integer parentId = dir.getChildId("..");
                if (parentId == null) {
                    // if for some reason ".." is missing, we cannot go up
                    return null;
                }
                currentNode = inodes.get(parentId);
                continue;
            }

            // normal segment: search among children
            if (!(currentNode instanceof DirectoryNode)) {
                return null;
            }
            DirectoryNode dir = (DirectoryNode) currentNode;
            Integer childId = dir.getChildId(segment);
            if (childId == null) {
                return null;
            }
            currentNode = inodes.get(childId);

            // If you wanted to resolve LinkNodes as symlinks too,
            // here you could check if currentNode is a LinkNode
            // and perform a recursive resolution on its targetPath.
        }

        return currentNode;
    }

    /**
     * Resolves the "parent" path for creation operations:
     * e.g., "/a/b/c" -> parent = "/a/b", name = "c"
     * Returns null if any intermediate directory does not exist
     * or if the final name is "." or "..".
     */
    public ResolvedPath resolveParentDirectory(String fullPath) {
        if (fullPath == null || fullPath.isEmpty()) {
            return null;
        }

        boolean isAbsolute = fullPath.startsWith("/");
        DirectoryNode current = isAbsolute ? getRootDirectory() : getCurrentDirectory();

        // Split and filter segments
        String[] segments = Arrays.stream(fullPath.split("/"))
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);

        // If there are no segments, the path is "/" or something similar
        if (segments.length == 0) {
            // it doesn't make sense to create something with an empty name or "/"
            return null;
        }

        // All segments except the last one determine the parent directory
        int lastIndex = segments.length - 1;
        for (int i = 0; i < lastIndex; i++) {
            String segment = segments[i];

            if (".".equals(segment)) {
                continue;
            }

            if ("..".equals(segment)) {
                Integer parentId = current.getChildId("..");
                if (parentId == null) {
                    return null;
                }
                INode parentNode = inodes.get(parentId);
                if (!(parentNode instanceof DirectoryNode)) {
                    return null;
                }
                current = (DirectoryNode) parentNode;
                continue;
            }

            Integer childId = current.getChildId(segment);
            if (childId == null) {
                // an intermediate directory does not exist
                return null;
            }
            INode childNode = inodes.get(childId);
            if (!(childNode instanceof DirectoryNode)) {
                // an intermediate segment is not a directory
                return null;
            }
            current = (DirectoryNode) childNode;
        }

        String name = segments[lastIndex];

        // it doesn't make sense to create nodes named "." or ".."
        if (".".equals(name) || "..".equals(name)) {
            return null;
        }

        return new ResolvedPath(current, name);
    }

    /**
     * Resolves a path that may include the star wildcard.
     * The star matches all entries inside the current directory segment.
     *
     * Examples:
     * - "*" when in /tmp matches every entry in /tmp
     * - "docs/*" matches every entry inside /docs
     *
     * Patterns like "*.txt" are NOT supported; the star must be the entire segment.
     */
    public List<PathMatch> resolvePathWithWildcards(String path) {
        if (path == null || path.isEmpty()) {
            return List.of();
        }

        boolean hasStar = Arrays.stream(path.split("/")).anyMatch(seg -> "*".equals(seg));
        if (!hasStar) {
            INode node = resolvePath(path);
            if (node == null) {
                return List.of();
            }
            ResolvedPath rp = resolveParentDirectory(path);
            DirectoryNode parent = rp != null ? rp.getParent() : null;
            String name = rp != null ? rp.getName() : path;
            return List.of(new PathMatch(path, parent, name, node));
        }

        boolean isAbsolute = path.startsWith("/");
        DirectoryNode start = isAbsolute ? getRootDirectory() : getCurrentDirectory();
        String[] segments = Arrays.stream(path.split("/"))
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);

        List<PathMatch> results = new ArrayList<>();
        expandStar(start, null, segments, 0, new ArrayList<>(), results, isAbsolute);
        return results;
    }

    private void expandStar(INode currentNode,
                            DirectoryNode parent,
                            String[] segments,
                            int index,
                            List<String> builtSegments,
                            List<PathMatch> results,
                            boolean absolute) {
        if (index == segments.length) {
            String name = builtSegments.isEmpty() ? null : builtSegments.get(builtSegments.size() - 1);
            results.add(new PathMatch(buildPath(builtSegments, absolute), parent, name, currentNode));
            return;
        }

        String segment = segments[index];

        if (".".equals(segment)) {
            expandStar(currentNode, parent, segments, index + 1, builtSegments, results, absolute);
            return;
        }

        if ("..".equals(segment)) {
            if (!(currentNode instanceof DirectoryNode)) {
                return;
            }
            DirectoryNode dir = (DirectoryNode) currentNode;
            Integer parentId = dir.getChildId("..");
            if (parentId == null) {
                return;
            }
            INode parentNode = inodes.get(parentId);
            if (!(parentNode instanceof DirectoryNode)) {
                return;
            }
            List<String> newBuilt = new ArrayList<>(builtSegments);
            if (!newBuilt.isEmpty()) {
                newBuilt.remove(newBuilt.size() - 1);
            }
            expandStar(parentNode, (DirectoryNode) parentNode, segments, index + 1, newBuilt, results, absolute);
            return;
        }

        if (!(currentNode instanceof DirectoryNode)) {
            return;
        }
        DirectoryNode dir = (DirectoryNode) currentNode;

        if ("*".equals(segment)) {
            for (String childName : dir.getChildren().keySet()) {
                if (".".equals(childName) || "..".equals(childName)) {
                    continue;
                }
                Integer childId = dir.getChildId(childName);
                if (childId == null) {
                    continue;
                }
                INode childNode = inodes.get(childId);
                List<String> newBuilt = new ArrayList<>(builtSegments);
                newBuilt.add(childName);
                expandStar(childNode, dir, segments, index + 1, newBuilt, results, absolute);
            }
        } else if (segment.contains("*")) {
            // Unsupported pattern such as "*.txt" -> no matches
            return;
        } else {
            Integer childId = dir.getChildId(segment);
            if (childId == null) {
                return;
            }
            INode childNode = inodes.get(childId);
            List<String> newBuilt = new ArrayList<>(builtSegments);
            newBuilt.add(segment);
            expandStar(childNode, dir, segments, index + 1, newBuilt, results, absolute);
        }
    }

    private String buildPath(List<String> segments, boolean absolute) {
        if (segments.isEmpty()) {
            return absolute ? "/" : "";
        }
        String joined = String.join("/", segments);
        return absolute ? "/" + joined : joined;
    }
    
    /**
     * Resets the filesystem to its initial empty state.
     * This is useful for testing and when loading a filesystem from persistence.
     * Clears all inodes and reinitializes with an empty root directory.
     */
    public void reset() {
        this.inodes.clear();
        this.nextAvailableId = 0;

        // Reinitialize Root Directory
        this.rootId = generateId();
        DirectoryNode root = new DirectoryNode(rootId);
        inodes.put(rootId, root);

        // Root directory references itself for "." and ".."
        root.addChild("..", rootId);

        this.currentDirectoryId = rootId;
    }

    /**
     * Returns the next available ID counter. Used by the mapper during loading.
     */
    public int getNextAvailableId() {
        return nextAvailableId;
    }

    /**
     * Sets the next available ID counter. Used by the mapper during loading.
     */
    public void setNextAvailableId(int nextAvailableId) {
        this.nextAvailableId = nextAvailableId;
    }

    /**
     * Returns the root ID.
     */
    public int getRootId() {
        return rootId;
    }

    /**
     * Directly adds an inode to the table. Used by the mapper during loading.
     */
    public void addInode(int id, INode node) {
        inodes.put(id, node);
    }
}
