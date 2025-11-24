package ch.supsi.fscli.backend.business.filesystem;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class DirectoryNode extends INode {

    private final Map<String, INode> children;

    public DirectoryNode(String name, int inodeId) {
        super(name, inodeId);
        this.children = new HashMap<>();
    }

    @Override
    public boolean isDirectory() {
        return true;
    }

    /**
     * Adds a new child. Throws IllegalArgumentException if the name already exists.
     */
    public void addChild(INode node) {
        if (node == null) {
            throw new IllegalArgumentException("Node cannot be null");
        }

        String nodeName = node.getName();
        if (children.containsKey(nodeName)) {
            throw new IllegalArgumentException("Name already exists in directory: " + nodeName);
        }

        children.put(nodeName, node);
        node.setParent(this);
    }

    /**
     * Removes a child by name.
     * Returns true if the child was removed.
     */
    public boolean removeChild(String name) {
        return children.remove(name) != null;
    }

    /**
     * Returns the child node by name, or null if not present.
     */
    public INode getChild(String name) {
        return children.get(name);
    }

    /**
     * Returns an unmodifiable view of the children.
     */
    public Collection<INode> listChildren() {
        return Collections.unmodifiableCollection(children.values());
    }

    /**
     * Checks whether the directory contains an entry.
     */
    public boolean contains(String name) {
        return children.containsKey(name);
    }

    /**
     * Ensures this directory is empty (for rmdir).
     */
    public boolean isEmpty() {
        return children.isEmpty();
    }

    /**
     * Renames a child while preserving its inode and structure.
     */
    public void renameChild(String oldName, String newName) {
        if (!children.containsKey(oldName))
            throw new IllegalArgumentException("No such file or directory: " + oldName);

        if (children.containsKey(newName))
            throw new IllegalArgumentException("Destination already exists: " + newName);

        INode node = children.remove(oldName);
        node.setName(newName);
        children.put(newName, node);
    }

    /**
     * For debugging.
     */
    @Override
    public String toString() {
        return "DirectoryNode(" + getName() + ")";
    }
}
