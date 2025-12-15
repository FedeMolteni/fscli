package ch.supsi.fscli.backend.application.persistence;

import com.google.inject.Inject;

import java.io.IOException;

public class PersistanceController implements PersistanceControllerInterface {

    private final PersistanceBusinessInterface persistenceModel;

    @Inject
    public PersistanceController(PersistanceBusinessInterface persistanceModel) {
        this.persistenceModel = persistanceModel;
    }

    /**
     * Salva il filesystem business corrente (FileSystem.getInstance()) in un file JSON.
     *
     * @param filePath Il percorso assoluto del file dove salvare il filesystem.
     * @throws IOException Se si verifica un errore durante la scrittura del file.
     */
    @Override
    public void saveFileSystem(String filePath) throws IOException {
        this.persistenceModel.saveFileSystem(filePath);
    }

    /**
     * Carica il filesystem da un file JSON e ricostruisce il FileSystem.getInstance().
     * Il filesystem viene resettato prima del caricamento.
     *
     * @param filePath Il percorso assoluto del file da cui caricare il filesystem.
     * @throws IOException Se si verifica un errore durante la lettura del file.
     */
    @Override
    public void loadFileSystem(String filePath) throws IOException {
        this.persistenceModel.loadFileSystem(filePath);
    }
}