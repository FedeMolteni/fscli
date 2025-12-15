package ch.supsi.fscli.frontend.controller;

/**
 * Interfaccia per il controller del filesystem.
 */
public interface FileSystemControllerInterface extends EventHandler {
    String processCommand(String s);
}
