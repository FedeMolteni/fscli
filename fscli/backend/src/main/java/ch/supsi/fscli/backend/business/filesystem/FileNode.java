package ch.supsi.fscli.backend.business.filesystem;

public class FileNode extends INode {

    public FileNode(int id) {
        super(id, NodeType.FILE);
    }
}