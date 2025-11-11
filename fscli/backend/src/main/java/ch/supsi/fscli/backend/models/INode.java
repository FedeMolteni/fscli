package ch.supsi.fscli.backend.models;

import ch.supsi.fscli.backend.models.FileNode;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import ch.supsi.fscli.backend.models.DirectoryNode;

/**
 * Interfaccia base per un nodo del filesystem (File o Directory).
 * Utilizza annotazioni Jackson per la serializzazione polimorfica.
 * Questo aggiungerà un campo "type" al JSON (es. "type": "directory")
 * per sapere quale classe usare durante la deserializzazione.
 */
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = DirectoryNode.class, name = "directory"),
        @JsonSubTypes.Type(value = FileNode.class, name = "file")
})
public interface INode {
    String getName();
    void setName(String name);
}