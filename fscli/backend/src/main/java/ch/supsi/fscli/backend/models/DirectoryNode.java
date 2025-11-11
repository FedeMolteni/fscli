package ch.supsi.fscli.backend.models;

import java.util.ArrayList;
import java.util.List;

public class DirectoryNode implements INode {
    private String name;
    private List<INode> children = new ArrayList<>();

    // Costruttore vuoto necessario per Jackson
    public DirectoryNode() {}

    public DirectoryNode(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    public List<INode> getChildren() {
        return children;
    }

    public void setChildren(List<INode> children) {
        this.children = children;
    }

    // Metodo di utilità
    public void addChild(INode node) {
        this.children.add(node);
    }
}