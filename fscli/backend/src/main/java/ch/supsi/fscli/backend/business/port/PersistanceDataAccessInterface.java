package ch.supsi.fscli.backend.business.port;

import ch.supsi.fscli.backend.business.persistence.dto.FileSystemState;
import java.io.IOException;

public interface PersistanceDataAccessInterface {

    /**
     * Legge un file JSON dal disco e lo deserializza in un FileSystemState.
     *
     * @param filePath Il percorso del file.
     * @return Il FileSystemState deserializzato.
     * @throws IOException Se la lettura o il parsing falliscono.
     */
    FileSystemState load(String filePath) throws IOException;

    /**
     * Serializza un FileSystemState in un file JSON sul disco.
     *
     * @param state Il FileSystemState da salvare.
     * @param filePath Il percorso dove salvare il file.
     * @throws IOException Se la scrittura fallisce.
     */
    void save(FileSystemState state, String filePath) throws IOException;
}
