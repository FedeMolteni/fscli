package ch.supsi.fscli.frontend.model;

/**
 * Interfaccia per il modello del filesystem.
 */
public interface FileSystemModelInterface extends AbstractModelInterface {
    String processCommand(String s);
    String getCurrentFilePath();
    void setCurrentFilePath(String currentFilePath);
}
