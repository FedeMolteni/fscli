package ch.supsi.fscli.frontend.model;

import ch.supsi.fscli.backend.application.commands.CommandControllerInterface;
import ch.supsi.fscli.backend.di.BackendInjector;
import ch.supsi.fscli.frontend.observer.EventType;
import com.google.inject.Inject;
import com.google.inject.Singleton;

@Singleton
public class FileSystemModel extends AbstractModel implements FileSystemModelInterface {

    private final CommandControllerInterface commandController;

    // Percorso del file corrente del filesystem (null se nuovo filesystem non salvato)
    private String currentFilePath;

    @Inject
    public FileSystemModel() {
        // Ottieni CommandController dal backend injector usando dependency injection
        commandController = BackendInjector.getInstance(CommandControllerInterface.class);
        currentFilePath = null;
    }

    /**
     * Delegates to backend's CommandController to parse, interpret & execute command.
     * Emits COMMAND_EXECUTED event after execution.
     * For write commands, also emits FILESYSTEM_CHANGED and sets hasUnsavedChanges flag.
     *
     * @param s - user's input in text area
     * @return the output of the command or null if no valid expression was found
     */
    @Override
    public String processCommand(String s) {
        if (s == null || s.isEmpty()) {
            return null;
        }

        String result = commandController.processCommand(s);

        // Notifica observers dell'esecuzione del comando
        notifyEvent(EventType.COMMAND_EXECUTED, result);

        // Se il comando modifica lo stato, notifica filesystem changed
        if (!isReadOnlyCommand(s)) {
            setHasUnsavedChanges(true);
            notifyEvent(EventType.FILESYSTEM_CHANGED, s);
        }

        System.out.println("(Frontend) FilesystemModel processCommand result: " + result);

        return result;
    }

    /**
     * Determina se un comando è read-only (non modifica il filesystem).
     *
     * @param command - il comando da verificare
     * @return true se il comando è read-only, false altrimenti
     */
    private boolean isReadOnlyCommand(String command) {
        String cmd = command.trim().toLowerCase();
        return cmd.startsWith("ls") || cmd.startsWith("pwd") ||
               cmd.startsWith("help") || cmd.startsWith("clear");
    }

    /**
     * Restituisce il percorso del file corrente del filesystem.
     *
     * @return il percorso del file o null se il filesystem non è stato ancora salvato
     */
    @Override
    public String getCurrentFilePath() {
        return currentFilePath;
    }

    /**
     * Imposta il percorso del file corrente del filesystem.
     *
     * @param currentFilePath - il percorso del file (null per resettare)
     */
    @Override
    public void setCurrentFilePath(String currentFilePath) {
        this.currentFilePath = currentFilePath;
    }

}
