package ch.supsi.fscli.backend.dataaccess;

import ch.supsi.fscli.backend.business.PersistanceDataAccessInterface;
import ch.supsi.fscli.backend.models.DirectoryNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.File;
import java.io.IOException;

public class PersistanceDataAccess implements PersistanceDataAccessInterface {

    private static PersistanceDataAccess myself;
    private final ObjectMapper objectMapper;

    protected PersistanceDataAccess() {
        this.objectMapper = new ObjectMapper();
        // Configurazione per scrivere il JSON indentato
        // (rimuovere questa riga se si vogliono file compatti)
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public static PersistanceDataAccess getInstance() {
        if (myself == null) {
            myself = new PersistanceDataAccess();
        }
        return myself;
    }

    @Override
    public DirectoryNode load(String filePath) throws IOException {
        // Deserializza il file JSON direttamente nel POJO DirectoryNode
        // Jackson gestirà automaticamente INode, FileNode e DirectoryNode
        return objectMapper.readValue(new File(filePath), DirectoryNode.class);
    }

    @Override
    public void save(DirectoryNode root, String filePath) throws IOException {
        // Serializza l'oggetto POJO direttamente nel file JSON
        objectMapper.writeValue(new File(filePath), root);
    }
}