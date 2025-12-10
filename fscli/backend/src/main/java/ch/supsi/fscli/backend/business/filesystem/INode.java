package ch.supsi.fscli.backend.business.filesystem;

public abstract class INode {
    private final int id;
    private final NodeType type;

    // Hard link counter.
    // When you create a file, it's 1. If you do 'ln', it becomes 2.
    // 'rm' decrements this number. If it reaches 0, the inode is removed from the system.
    private int linkCount;

    protected INode(int id, NodeType type) {
        this.id = id;
        this.type = type;
        this.linkCount = 0;
    }

    public int getId() { return id; }
    public NodeType getType() { return type; }
    public int getLinkCount() { return linkCount; }
    public void incrementLinkCount() { this.linkCount++; }
    public void decrementLinkCount() { this.linkCount--; }
}