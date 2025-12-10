package ch.supsi.fscli.backend.application.persistence;

import java.io.IOException;

public interface PersistanceBusinessInterface {

    /**
     * Serializza l'intero filesystem business (FileSystem.getInstance())
     * e lo salva in un file JSON nel percorso specificato.
     *
     * @param filePath Il percorso assoluto del file (es. "/Users/utente/fs.json").
     * @throws IOException Se si verifica un errore durante la scrittura del file.
     */
    void saveFileSystem(String filePath) throws IOException;

    /**
     * Legge un file JSON dal percorso specificato, lo deserializza
     * e ricostruisce il filesystem business (FileSystem.getInstance()).
     * Il filesystem viene resettato prima del caricamento.
     *
     * @param filePath Il percorso assoluto del file da caricare (es. "/Users/utente/fs.json").
     * @throws IOException Se si verifica un errore durante la lettura o il parsing del file.
     */
    void loadFileSystem(String filePath) throws IOException;
}