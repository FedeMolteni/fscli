package ch.supsi.fscli.frontend.model;

import ch.supsi.fscli.backend.application.commands.CommandController;

public class FileSystemModel extends AbstractModel {

    private static FileSystemModel myself;

    private final CommandController commandController;

    private FileSystemModel() {
        commandController = CommandController.getInstance();
    }

    public static FileSystemModel getInstance() {
        if (myself == null) {
            myself = new FileSystemModel();
        }

        return myself;
    }

    /**
     * Delegates to backend's CommandController to parse, interpret & execute command
     * @param s - user's input in text area
     * @return the output of the command or null if no valid expression was found
     */
    public String processCommand(String s) {
        if (s == null || s.isEmpty()) {
            return null;
        }

        return commandController.processCommand(s);
    }

}
