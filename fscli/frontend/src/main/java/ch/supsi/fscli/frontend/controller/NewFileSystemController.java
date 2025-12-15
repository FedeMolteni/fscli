package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.backend.application.filesystem.FileSystemBusinessInterface;
import ch.supsi.fscli.backend.di.BackendInjector;
import ch.supsi.fscli.frontend.model.AbstractModelInterface;
import ch.supsi.fscli.frontend.model.FileSystemModel;
import ch.supsi.fscli.frontend.view.CommandLineViewFxml;
import ch.supsi.fscli.frontend.view.OutputViewFxml;
import ch.supsi.fscli.frontend.view.LogViewFxml;
import com.google.inject.Inject;
import com.google.inject.Singleton;

@Singleton
public class NewFileSystemController implements NewFileSystemControllerInterface {

    private final FileSystemModel fileSystemModel;
    private final OutputViewFxml outputView;
    private final LogViewFxml logView;
    private final CommandLineViewFxml commandLineView;
    private final FeedbackController feedbackController;
    private final FileSystemBusinessInterface fileSystem;

    @Inject
    public NewFileSystemController(
            FileSystemModel fileSystemModel,
            OutputViewFxml outputView,
            LogViewFxml logView,
            CommandLineViewFxml commandLineView,
            FeedbackController feedbackController) {
        this.fileSystemModel = fileSystemModel;
        this.outputView = outputView;
        this.logView = logView;
        this.commandLineView = commandLineView;
        this.feedbackController = feedbackController;
        this.fileSystem = BackendInjector.getInstance(FileSystemBusinessInterface.class);
    }

    /**
     * Crea un nuovo filesystem vuoto.
     * Resetta il filesystem corrente e abilita i componenti di input.
     *
     * @param model - il model da resettare
     */
    @Override
    public void handleNew(AbstractModelInterface model) {
        // Resetta il filesystem usando dependency injection
        fileSystem.reset();

        // Resetta il percorso del file corrente (nuovo filesystem non salvato)
        fileSystemModel.setCurrentFilePath(null);

        // Resetta il flag delle modifiche non salvate
        if (model != null) {
            model.setHasUnsavedChanges(false);
        }

        // Pulisce output e log dai messaggi placeholder
        outputView.clear();
        logView.clear();

        // Abilita i componenti di input
        commandLineView.enableInputComponents();

        // Log dell'operazione
        feedbackController.appendLocalizedMessage("log.newFileSystem");
    }
}
