package ch.supsi.fscli.backend.business.persistence.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

/**
 * Rappresenta i dati di un INode in forma serializzabile.
 * Questa classe è un DTO che contiene tutti i dati necessari per ricostruire un INode.
 */
public class INodeData {
    private final int id;
    private final String type; // "FILE", "DIRECTORY", "LINK"
    private final int linkCount;

    // Solo per directory: mappa nome -> inode ID
    private final Map<String, Integer> children;

    // Solo per link simbolici: path di destinazione
    private final String targetPath;

    @JsonCreator
    public INodeData(
            @JsonProperty("id") int id,
            @JsonProperty("type") String type,
            @JsonProperty("linkCount") int linkCount,
            @JsonProperty("children") Map<String, Integer> children,
            @JsonProperty("targetPath") String targetPath
    ) {
        this.id = id;
        this.type = type;
        this.linkCount = linkCount;
        this.children = children;
        this.targetPath = targetPath;
    }

    public int getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public int getLinkCount() {
        return linkCount;
    }

    public Map<String, Integer> getChildren() {
        return children;
    }

    public String getTargetPath() {
        return targetPath;
    }
}
