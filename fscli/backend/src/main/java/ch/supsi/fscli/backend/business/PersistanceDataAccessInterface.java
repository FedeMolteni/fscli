package ch.supsi.fscli.backend.business;

import ch.supsi.fscli.backend.models.DirectoryNode;
import java.io.IOException;

public interface PersistanceDataAccessInterface {

    /**
     * Legge un file JSON dal disco e lo deserializza in un DirectoryNode.
     *
     * @param filePath Il percorso del file.
     * @return Il DirectoryNode radice.
     * @throws IOException Se la lettura o il parsing falliscono.
     */
    DirectoryNode load(String filePath) throws IOException;

    /**
     * Serializza un DirectoryNode in un file JSON sul disco.
     *
     * @param root Il DirectoryNode radice da salvare.
     * @param filePath Il percorso dove salvare il file.
     * @throws IOException Se la scrittura fallisce.
     */
    void save(DirectoryNode root, String filePath) throws IOException;
}