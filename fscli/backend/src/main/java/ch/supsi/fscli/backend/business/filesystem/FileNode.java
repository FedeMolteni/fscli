package ch.supsi.fscli.backend.business.filesystem;

public class FileNode extends INode {

    public FileNode(String name, int inodeId) {
        super(name, inodeId);
    }

    @Override
    public boolean isDirectory() {
        return false;
    }
}
