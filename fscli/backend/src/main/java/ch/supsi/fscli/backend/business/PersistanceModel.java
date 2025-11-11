package ch.supsi.fscli.backend.business;

import ch.supsi.fscli.backend.application.PersistanceBusinessInterface;
import ch.supsi.fscli.backend.dataaccess.PersistanceDataAccess;
import ch.supsi.fscli.backend.models.DirectoryNode;
import java.io.IOException;

public class PersistanceModel implements PersistanceBusinessInterface {

    private static PersistanceModel myself;
    private final PersistanceDataAccessInterface persistanceDao;

    protected PersistanceModel() {
        this.persistanceDao = PersistanceDataAccess.getInstance();
    }

    public static PersistanceModel getInstance() {
        if (myself == null) {
            myself = new PersistanceModel();
        }
        return myself;
    }

    @Override
    public void saveFileSystem(DirectoryNode root, String filePath) throws IOException {
        // delega al DAO
        persistanceDao.save(root, filePath);
    }

    @Override
    public DirectoryNode loadFileSystem(String filePath) throws IOException {
        // delega al DAO
        return persistanceDao.load(filePath);
    }
}