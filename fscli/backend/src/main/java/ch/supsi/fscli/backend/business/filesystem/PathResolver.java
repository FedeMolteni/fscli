package ch.supsi.fscli.backend.business.filesystem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Handles all path resolution operations including wildcards.
 *
 * Responsibilities:
 * - Resolve absolute and relative paths
 * - Resolve parent directories for creation operations
 * - Resolve paths with wildcard patterns
 * - Expand wildcard patterns using a WildcardMatcher strategy
 *
 * SOLID:
 * - Single Responsibility: path resolution only
 * - Open/Closed: Extensible via WildcardMatcher strategy
 * - Dependency Inversion: Depends on InodeManager abstraction
 */
public class PathResolver {
    private final InodeManager inodeManager;
    private final WildcardMatcher wildcardMatcher;

    public PathResolver(InodeManager inodeManager, WildcardMatcher wildcardMatcher) {
        this.inodeManager = inodeManager;
        this.wildcardMatcher = wildcardMatcher;
    }

    /**
     * Resolves a path (absolute or relative) and returns the corresponding INode.
     *
     * @param path the path to resolve
     * @param startDir the starting directory (current directory for relative paths)
     * @return the resolved INode, or null if not found
     */
    public INode resolvePath(String path, DirectoryNode startDir) {
        if (path == null || path.isEmpty()) {
            return startDir;
        }

        // Special case for root "/"
        if ("/".equals(path)) {
            return getRootDirectory(startDir);
        }

        boolean isAbsolute = path.startsWith("/");
        DirectoryNode current = isAbsolute ? getRootDirectory(startDir) : startDir;

        // Split and filter segments
        String[] segments = Arrays.stream(path.split("/"))
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);

        INode currentNode = current;

        for (String segment : segments) {
            if (".".equals(segment)) {
                continue;
            }

            if ("..".equals(segment)) {
                if (currentNode.getType() != NodeType.DIRECTORY) {
                    return null;
                }
                DirectoryNode dir = (DirectoryNode) currentNode;
                Integer parentId = dir.getChildId("..");
                if (parentId == null) {
                    return null;
                }
                currentNode = inodeManager.getInode(parentId);
                continue;
            }

            // Normal segment
            if (currentNode.getType() != NodeType.DIRECTORY) {
                return null;
            }
            DirectoryNode dir = (DirectoryNode) currentNode;
            Integer childId = dir.getChildId(segment);
            if (childId == null) {
                return null;
            }
            currentNode = inodeManager.getInode(childId);
        }

        return currentNode;
    }

    /**
     * Resolves the parent directory for creation operations.
     *
     * @param fullPath the full path (e.g., "/a/b/c")
     * @param startDir the starting directory
     * @return ResolvedPath containing parent directory and name, or null if invalid
     */
    public FileSystem.ResolvedPath resolveParentDirectory(String fullPath, DirectoryNode startDir) {
        if (fullPath == null || fullPath.isEmpty()) {
            return null;
        }

        boolean isAbsolute = fullPath.startsWith("/");
        DirectoryNode current = isAbsolute ? getRootDirectory(startDir) : startDir;

        // Split and filter segments
        String[] segments = Arrays.stream(fullPath.split("/"))
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);

        if (segments.length == 0) {
            return null;
        }

        // Navigate to parent directory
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
                INode parentNode = inodeManager.getInode(parentId);
                if (parentNode.getType() != NodeType.DIRECTORY) {
                    return null;
                }
                current = (DirectoryNode) parentNode;
                continue;
            }

            Integer childId = current.getChildId(segment);
            if (childId == null) {
                return null;
            }
            INode childNode = inodeManager.getInode(childId);
            if (childNode.getType() != NodeType.DIRECTORY) {
                return null;
            }
            current = (DirectoryNode) childNode;
        }

        String name = segments[lastIndex];

        // Validate name
        if (".".equals(name) || "..".equals(name)) {
            return null;
        }

        return new FileSystem.ResolvedPath(current, name);
    }

    /**
     * Resolves a path that may include wildcard patterns.
     *
     * @param path the path with possible wildcards
     * @param startDir the starting directory
     * @return list of PathMatch objects for all matches
     */
    public List<FileSystem.PathMatch> resolvePathWithWildcards(String path, DirectoryNode startDir) {
        if (path == null || path.isEmpty()) {
            return List.of();
        }

        // Check if path contains wildcards
        boolean hasStar = Arrays.stream(path.split("/"))
                .anyMatch(seg -> wildcardMatcher.hasWildcards(seg));

        if (!hasStar) {
            // No wildcards: simple resolution
            INode node = resolvePath(path, startDir);
            if (node == null) {
                return List.of();
            }
            FileSystem.ResolvedPath rp = resolveParentDirectory(path, startDir);
            DirectoryNode parent = rp != null ? rp.getParent() : null;
            String name = rp != null ? rp.getName() : path;
            return List.of(new FileSystem.PathMatch(path, parent, name, node));
        }

        // Has wildcards: expand them
        boolean isAbsolute = path.startsWith("/");
        DirectoryNode start = isAbsolute ? getRootDirectory(startDir) : startDir;
        String[] segments = Arrays.stream(path.split("/"))
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);

        List<FileSystem.PathMatch> results = new ArrayList<>();
        expandWildcards(start, null, segments, 0, new ArrayList<>(), results, isAbsolute);
        return results;
    }

    /**
     * Recursively expands wildcard patterns in path segments.
     */
    private void expandWildcards(INode currentNode,
                                  DirectoryNode parent,
                                  String[] segments,
                                  int index,
                                  List<String> builtSegments,
                                  List<FileSystem.PathMatch> results,
                                  boolean absolute) {
        if (index == segments.length) {
            String name = builtSegments.isEmpty() ? null : builtSegments.get(builtSegments.size() - 1);
            results.add(new FileSystem.PathMatch(buildPath(builtSegments, absolute), parent, name, currentNode));
            return;
        }

        String segment = segments[index];

        if (".".equals(segment)) {
            expandWildcards(currentNode, parent, segments, index + 1, builtSegments, results, absolute);
            return;
        }

        if ("..".equals(segment)) {
            if (currentNode.getType() != NodeType.DIRECTORY) {
                return;
            }
            DirectoryNode dir = (DirectoryNode) currentNode;
            Integer parentId = dir.getChildId("..");
            if (parentId == null) {
                return;
            }
            INode parentNode = inodeManager.getInode(parentId);
            if (parentNode.getType() != NodeType.DIRECTORY) {
                return;
            }
            List<String> newBuilt = new ArrayList<>(builtSegments);
            if (!newBuilt.isEmpty()) {
                newBuilt.remove(newBuilt.size() - 1);
            }
            expandWildcards(parentNode, (DirectoryNode) parentNode, segments, index + 1, newBuilt, results, absolute);
            return;
        }

        if (currentNode.getType() != NodeType.DIRECTORY) {
            return;
        }
        DirectoryNode dir = (DirectoryNode) currentNode;

        // Check if segment has wildcards
        if (wildcardMatcher.hasWildcards(segment)) {
            // Match against all children
            for (String childName : dir.getChildren().keySet()) {
                if (".".equals(childName) || "..".equals(childName)) {
                    continue;
                }

                if (wildcardMatcher.matches(segment, childName)) {
                    Integer childId = dir.getChildId(childName);
                    if (childId == null) {
                        continue;
                    }
                    INode childNode = inodeManager.getInode(childId);
                    List<String> newBuilt = new ArrayList<>(builtSegments);
                    newBuilt.add(childName);
                    expandWildcards(childNode, dir, segments, index + 1, newBuilt, results, absolute);
                }
            }
        } else {
            // Normal segment: exact match
            Integer childId = dir.getChildId(segment);
            if (childId == null) {
                return;
            }
            INode childNode = inodeManager.getInode(childId);
            List<String> newBuilt = new ArrayList<>(builtSegments);
            newBuilt.add(segment);
            expandWildcards(childNode, dir, segments, index + 1, newBuilt, results, absolute);
        }
    }

    /**
     * Builds a path string from segments.
     */
    private String buildPath(List<String> segments, boolean absolute) {
        if (segments.isEmpty()) {
            return absolute ? "/" : "";
        }
        String joined = String.join("/", segments);
        return absolute ? "/" + joined : joined;
    }

    /**
     * Gets the root directory by traversing upwards from any directory.
     */
    private DirectoryNode getRootDirectory(DirectoryNode dir) {
        DirectoryNode current = dir;
        while (true) {
            Integer parentId = current.getChildId("..");
            if (parentId == null || parentId == current.getId()) {
                return current;
            }
            INode parent = inodeManager.getInode(parentId);
            if (parent.getType() != NodeType.DIRECTORY) {
                return current;
            }
            DirectoryNode parentDir = (DirectoryNode) parent;
            if (parentDir.getId() == current.getId()) {
                return current;
            }
            current = parentDir;
        }
    }
}
