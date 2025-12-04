package ch.supsi.fscli.backend.dataaccess.persistence;

import ch.supsi.fscli.backend.business.persistence.dto.FileSystemState;
import ch.supsi.fscli.backend.business.port.PersistanceDataAccessInterface;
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
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public static PersistanceDataAccess getInstance() {
        if (myself == null) {
            myself = new PersistanceDataAccess();
        }
        return myself;
    }

    @Override
    public FileSystemState load(String filePath) throws IOException {
        // Deserializza il file JSON in FileSystemState
        return objectMapper.readValue(new File(filePath), FileSystemState.class);
    }

    @Override
    public void save(FileSystemState state, String filePath) throws IOException {
        // Serializza FileSystemState in JSON
        objectMapper.writeValue(new File(filePath), state);
    }
}