package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import ch.supsi.fscli.frontend.model.AbstractModel;
import ch.supsi.fscli.frontend.model.FileSystemModel;
import ch.supsi.fscli.frontend.view.CommandLineViewFxml;
import ch.supsi.fscli.frontend.view.OutputViewFxml;
import ch.supsi.fscli.frontend.view.LogViewFxml;

public class NewFileSystemController {

    private static NewFileSystemController myself;

    private NewFileSystemController() {}

    public static NewFileSystemController getInstance() {
        if (myself == null) {
            myself = new NewFileSystemController();
        }
        return myself;
    }

    /**
     * Crea un nuovo filesystem vuoto.
     * Resetta il filesystem corrente e abilita i componenti di input.
     *
     * @param model - il model da resettare
     */
    public void handleNew(AbstractModel model) {
        // Resetta il filesystem
        FileSystem.getInstance().reset();

        // Resetta il percorso del file corrente (nuovo filesystem non salvato)
        FileSystemModel fileSystemModel = FileSystemModel.getInstance();
        fileSystemModel.setCurrentFilePath(null);

        // Resetta il flag delle modifiche non salvate
        if (model != null) {
            model.setHasUnsavedChanges(false);
        }

        // Pulisce output e log dai messaggi placeholder
        OutputViewFxml.getInstance().clear();
        LogViewFxml.getInstance().clear();

        // Abilita i componenti di input
        CommandLineViewFxml commandLineView = CommandLineViewFxml.getInstance();
        commandLineView.enableInputComponents();

        // Log dell'operazione
        FeedbackController feedbackController = FeedbackController.getInstance();
        feedbackController.appendLocalizedMessage("log.newFileSystem");
    }
}
