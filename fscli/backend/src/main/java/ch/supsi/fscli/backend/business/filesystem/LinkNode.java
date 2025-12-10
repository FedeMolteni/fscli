package ch.supsi.fscli.backend.business.filesystem;

public class LinkNode extends INode {
    private final String targetPath; // Es: "../cartella/file.txt"

    public LinkNode(int id, String targetPath) {
        super(id, NodeType.LINK);
        this.targetPath = targetPath;
    }

    public String getTargetPath() { return targetPath; }
}