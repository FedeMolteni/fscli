package ch.supsi.fscli.backend.models;

public class FileNode implements INode {
    private String name;
    private String content;

    // Costruttore vuoto necessario per Jackson
    public FileNode() {}

    public FileNode(String name, String content) {
        this.name = name;
        this.content = content;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
