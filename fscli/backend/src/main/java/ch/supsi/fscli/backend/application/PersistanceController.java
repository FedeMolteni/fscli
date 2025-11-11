package ch.supsi.fscli.backend.application;

import ch.supsi.fscli.backend.business.PersistanceModel;
import ch.supsi.fscli.backend.models.DirectoryNode;
import java.io.IOException;

public class PersistanceController {
    private static PersistanceController myself;

    private final PersistanceBusinessInterface persistanceModel;

    protected PersistanceController() {
        this.persistanceModel = PersistanceModel.getInstance();
    }

    public static PersistanceController getInstance() {
        if (myself == null) {
            myself = new PersistanceController();
        }
        return myself;
    }

    /**
     * Chiama il modello di business per salvare il filesystem.
     */
    public void saveFileSystem(DirectoryNode root, String filePath) throws IOException {
        this.persistanceModel.saveFileSystem(root, filePath);
    }

    /**
     * Chiama il modello di business per caricare il filesystem.
     */
    public DirectoryNode loadFileSystem(String filePath) throws IOException {
        return this.persistanceModel.loadFileSystem(filePath);
    }
}