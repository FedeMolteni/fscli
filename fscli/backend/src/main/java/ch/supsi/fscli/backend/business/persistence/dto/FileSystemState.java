package ch.supsi.fscli.backend.business.persistence.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

/**
 * Rappresenta lo stato persistibile del filesystem.
 * Questa classe è un DTO (Data Transfer Object) usato per la serializzazione JSON.
 */
public class FileSystemState {
    private final int nextAvailableId;
    private final int rootId;
    private final int currentDirectoryId;
    private final Map<Integer, INodeData> inodes;

    @JsonCreator
    public FileSystemState(
            @JsonProperty("nextAvailableId") int nextAvailableId,
            @JsonProperty("rootId") int rootId,
            @JsonProperty("currentDirectoryId") int currentDirectoryId,
            @JsonProperty("inodes") Map<Integer, INodeData> inodes
    ) {
        this.nextAvailableId = nextAvailableId;
        this.rootId = rootId;
        this.currentDirectoryId = currentDirectoryId;
        this.inodes = inodes;
    }

    public int getNextAvailableId() {
        return nextAvailableId;
    }

    public int getRootId() {
        return rootId;
    }

    public int getCurrentDirectoryId() {
        return currentDirectoryId;
    }

    public Map<Integer, INodeData> getInodes() {
        return inodes;
    }
}
