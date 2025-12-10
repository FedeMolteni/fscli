package ch.supsi.fscli.backend.business.filesystem;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class DirectoryNode extends INode {
    // Map: File name (e.g. "foo.txt") -> Inode ID (e.g. 5)
    private final Map<String, Integer> children;

    public DirectoryNode(int id) {
        super(id, NodeType.DIRECTORY);
        this.children = new HashMap<>();
        // In Unix, every directory contains "." (itself) and ".." (parent).
        // But to simplify JSON persistence, we can handle '.' and ".." logically in the FileSystem.
        this.children.put(".", id);
    }

    public Map<String, Integer> getChildren() {
        return children;
    }

    public void addChild(String name, int inodeId) {
        children.put(name, inodeId);
    }

    public void removeChild(String name) {
        children.remove(name);
    }

    public Integer getChildId(String name) {
        return children.get(name);
    }
}