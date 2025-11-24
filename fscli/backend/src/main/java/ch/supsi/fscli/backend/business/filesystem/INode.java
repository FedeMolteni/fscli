package ch.supsi.fscli.backend.business.filesystem;

public abstract class INode {
    protected String name;
    protected DirectoryNode parent;
    protected int inodeId; // for hard link + ls -i

    public String getName() { return name; }
    public DirectoryNode getParent() { return parent; }

    public abstract boolean isDirectory();
}
