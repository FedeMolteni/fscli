package ch.supsi.fscli.backend.business.persistence;

import ch.supsi.fscli.backend.application.persistence.PersistanceBusinessInterface;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import ch.supsi.fscli.backend.business.persistence.dto.FileSystemState;
import ch.supsi.fscli.backend.business.port.PersistanceDataAccessInterface;
import ch.supsi.fscli.backend.dataaccess.persistence.PersistanceDataAccess;
import java.io.IOException;

public class PersistanceModel implements PersistanceBusinessInterface {

    private static PersistanceModel myself;
    private final PersistanceDataAccessInterface persistanceDao;
    private final FileSystemMapper mapper;

    protected PersistanceModel() {
        this.persistanceDao = PersistanceDataAccess.getInstance();
        this.mapper = new FileSystemMapper();
    }

    public static PersistanceModel getInstance() {
        if (myself == null) {
            myself = new PersistanceModel();
        }
        return myself;
    }

    @Override
    public void saveFileSystem(String filePath) throws IOException {
        // Get the business filesystem
        FileSystem fs = FileSystem.getInstance();

        // Convert business -> FileSystemState using mapper
        FileSystemState state = mapper.toState(fs);

        // Delegate to DAO for JSON serialization
        persistanceDao.save(state, filePath);
    }

    @Override
    public void loadFileSystem(String filePath) throws IOException {
        // Delegate to DAO for JSON deserialization
        FileSystemState state = persistanceDao.load(filePath);

        // Get the business filesystem
        FileSystem fs = FileSystem.getInstance();

        // Convert FileSystemState -> business using mapper (resets internally)
        mapper.fromState(state, fs);
    }
}
