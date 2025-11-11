package ch.supsi.fscli.backend.application;

import ch.supsi.fscli.backend.models.DirectoryNode;
import java.io.IOException;

public interface PersistanceBusinessInterface {

    /**
     * Serializza l'intero albero del filesystem (a partire dalla root)
     * e lo salva in un file JSON nel percorso specificato.
     *
     * @param root Il nodo radice del filesystem da salvare.
     * @param filePath Il percorso assoluto del file (es. "/Users/utente/fs.json").
     * @throws IOException Se si verifica un errore durante la scrittura del file.
     */
    void saveFileSystem(DirectoryNode root, String filePath) throws IOException;

    /**
     * Legge un file JSON dal percorso specificato, lo deserializza
     * e restituisce l'albero del filesystem (il nodo radice).
     *
     * @param filePath Il percorso assoluto del file da caricare (es. "/Users/utente/fs.json").
     * @return Il nodo radice del filesystem caricato.
     * @throws IOException Se si verifica un errore durante la lettura o il parsing del file.
     */
    DirectoryNode loadFileSystem(String filePath) throws IOException;
}