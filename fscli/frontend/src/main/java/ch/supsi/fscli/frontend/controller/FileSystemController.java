package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.frontend.model.FileSystemModel;

public class FileSystemController implements EventHandler {

    private static FileSystemController myself;

    private final FileSystemModel fileSystemModel;

    private FileSystemController() {
        fileSystemModel = FileSystemModel.getInstance();
    }

    public static FileSystemController getInstance() {
        if (myself == null) {
            myself = new FileSystemController();
        }

        return myself;
    }

    /**
     * Delegates to frontend's FileSystemModel to parse, interpret & execute command
     * @param s - user's input in text area
     * @return the output of the command or null if no valid expression was found
     */
    public String processCommand(String s) {
        if (s == null || s.isEmpty()) {
            return null;
        }

        return fileSystemModel.processCommand(s);
    }

}
