package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.frontend.model.FileSystemModel;
import com.google.inject.Inject;
import com.google.inject.Singleton;

@Singleton
public class FileSystemController implements FileSystemControllerInterface {

    private final FileSystemModel fileSystemModel;

    @Inject
    public FileSystemController(FileSystemModel fileSystemModel) {
        this.fileSystemModel = fileSystemModel;
    }

    /**
     * Delegates to frontend's FileSystemModel to parse, interpret & execute command
     * @param s - user's input in text area
     * @return the output of the command or null if no valid expression was found
     */
    @Override
    public String processCommand(String s) {
        if (s == null || s.isEmpty()) {
            return null;
        }

        return fileSystemModel.processCommand(s);
    }

}
