package ch.supsi.fscli.backend.business.filesystem;

public abstract class INode {

    protected String name;              // node name
    protected DirectoryNode parent;     // container directory (null only for root)
    protected final int inodeId;        // unique ID (used for hard links)

    protected INode(String name, int inodeId) {
        this.name = name;
        this.inodeId = inodeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String newName) {
        this.name = newName;
    }

    public DirectoryNode getParent() {
        return parent;
    }

    protected void setParent(DirectoryNode parent) {
        this.parent = parent;
    }

    public int getInodeId() {
        return inodeId;
    }

    /**
     * Indicates whether the node is a directory.
     */
    public abstract boolean isDirectory();
}
