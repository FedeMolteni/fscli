package ch.supsi.fscli.backend.application.persistence;

import ch.supsi.fscli.backend.business.persistence.PersistanceModel;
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
     * Salva il filesystem business corrente (FileSystem.getInstance()) in un file JSON.
     *
     * @param filePath Il percorso assoluto del file dove salvare il filesystem.
     * @throws IOException Se si verifica un errore durante la scrittura del file.
     */
    public void saveFileSystem(String filePath) throws IOException {
        this.persistanceModel.saveFileSystem(filePath);
    }

    /**
     * Carica il filesystem da un file JSON e ricostruisce il FileSystem.getInstance().
     * Il filesystem viene resettato prima del caricamento.
     *
     * @param filePath Il percorso assoluto del file da cui caricare il filesystem.
     * @throws IOException Se si verifica un errore durante la lettura del file.
     */
    public void loadFileSystem(String filePath) throws IOException {
        this.persistanceModel.loadFileSystem(filePath);
    }
}