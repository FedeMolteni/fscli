package ch.supsi.fscli.backend.business.persistence;

import ch.supsi.fscli.backend.application.persistence.PersistanceBusinessInterface;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import ch.supsi.fscli.backend.business.persistence.dto.FileSystemState;
import ch.supsi.fscli.backend.business.port.PersistanceDataAccessInterface;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import java.io.IOException;

@Singleton
public class PersistanceModel implements PersistanceBusinessInterface {

    private final PersistanceDataAccessInterface persistanceDao;
    private final FileSystemMapper mapper;
    private final FileSystem fileSystem;

    @Inject
    public PersistanceModel(PersistanceDataAccessInterface persistanceDao, FileSystem fileSystem) {
        this.persistanceDao = persistanceDao;
        this.fileSystem = fileSystem;
        this.mapper = new FileSystemMapper();
    }

    @Override
    public void saveFileSystem(String filePath) throws IOException {
        // Convert business -> FileSystemState using mapper
        FileSystemState state = mapper.toState(fileSystem);

        // Delegate to DAO for JSON serialization
        persistanceDao.save(state, filePath);
    }

    @Override
    public void loadFileSystem(String filePath) throws IOException {
        // Delegate to DAO for JSON deserialization
        FileSystemState state = persistanceDao.load(filePath);

        // Convert FileSystemState -> business using mapper (resets internally)
        mapper.fromState(state, fileSystem);
    }
}
