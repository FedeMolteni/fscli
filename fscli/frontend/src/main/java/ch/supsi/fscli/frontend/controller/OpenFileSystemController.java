package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.backend.application.persistence.PersistanceControllerInterface;
import ch.supsi.fscli.backend.di.BackendInjector;
import ch.supsi.fscli.frontend.model.AbstractModelInterface;
import ch.supsi.fscli.frontend.model.FileSystemModel;
import ch.supsi.fscli.frontend.view.CommandLineViewFxml;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

@Singleton
public class OpenFileSystemController implements OpenFileSystemControllerInterface {

    private final TranslationController translationsController;
    private final FileSystemModel fileSystemModel;
    private final CommandLineViewFxml commandLineView;
    private final FeedbackController feedbackController;
    private final PersistanceControllerInterface persistanceController;

    @Inject
    public OpenFileSystemController(
            TranslationController translationsController,
            FileSystemModel fileSystemModel,
            CommandLineViewFxml commandLineView,
            FeedbackController feedbackController) {
        this.translationsController = translationsController;
        this.fileSystemModel = fileSystemModel;
        this.commandLineView = commandLineView;
        this.feedbackController = feedbackController;
        this.persistanceController = BackendInjector.getInstance(PersistanceControllerInterface.class);
    }

    /**
     * Apre un filesystem esistente da file.
     * Mostra un FileChooser, carica il filesystem e abilita i componenti di input.
     *
     * @param model - il model da aggiornare
     */
    @Override
    public void handleOpen(AbstractModelInterface model) {
        // Crea il FileChooser
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(translationsController.translate("menu.open.title"));

        // Imposta filtri per i file JSON
        FileChooser.ExtensionFilter jsonFilter = new FileChooser.ExtensionFilter(
            translationsController.translate("menu.open.filter.json"), "*.json"
        );
        FileChooser.ExtensionFilter allFilter = new FileChooser.ExtensionFilter(
            translationsController.translate("menu.open.filter.all"), "*.*"
        );
        fileChooser.getExtensionFilters().addAll(jsonFilter, allFilter);
        fileChooser.setSelectedExtensionFilter(jsonFilter);

        // Mostra il dialogo
        File selectedFile = fileChooser.showOpenDialog(new Stage());

        // Se l'utente ha selezionato un file
        if (selectedFile != null) {
            try {
                // Carica il filesystem usando dependency injection
                String filePath = selectedFile.getAbsolutePath();
                persistanceController.loadFileSystem(filePath);

                // Imposta il percorso del file corrente
                fileSystemModel.setCurrentFilePath(filePath);

                // Resetta il flag delle modifiche non salvate
                if (model != null) {
                    model.setHasUnsavedChanges(false);
                }

                // Abilita i componenti di input
                commandLineView.enableInputComponents();

                // Log dell'operazione
                String message = translationsController.translate("log.openedFileSystem") + " " + selectedFile.getName();
                feedbackController.appendMessage(message);

            } catch (IOException e) {
                // Gestione errore
                String errorMessage = translationsController.translate("error.openFileSystem") + " " + e.getMessage();
                feedbackController.appendMessage(errorMessage);
            }
        }
    }
}
