package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.backend.business.persistence.PersistanceModel;
import ch.supsi.fscli.frontend.model.AbstractModel;
import ch.supsi.fscli.frontend.model.FileSystemModel;
import ch.supsi.fscli.frontend.view.CommandLineViewFxml;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

public class OpenFileSystemController {

    private static OpenFileSystemController myself;
    private final TranslationController translationsController = TranslationController.getInstance();

    private OpenFileSystemController() {}

    public static OpenFileSystemController getInstance() {
        if (myself == null) {
            myself = new OpenFileSystemController();
        }
        return myself;
    }

    /**
     * Apre un filesystem esistente da file.
     * Mostra un FileChooser, carica il filesystem e abilita i componenti di input.
     *
     * @param model - il model da aggiornare
     */
    public void handleOpen(AbstractModel model) {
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
                // Carica il filesystem
                PersistanceModel persistanceModel = PersistanceModel.getInstance();
                String filePath = selectedFile.getAbsolutePath();
                persistanceModel.loadFileSystem(filePath);

                // Imposta il percorso del file corrente
                FileSystemModel fileSystemModel = FileSystemModel.getInstance();
                fileSystemModel.setCurrentFilePath(filePath);

                // Resetta il flag delle modifiche non salvate
                if (model != null) {
                    model.setHasUnsavedChanges(false);
                }

                // Abilita i componenti di input
                CommandLineViewFxml commandLineView = CommandLineViewFxml.getInstance();
                commandLineView.enableInputComponents();

                // Log dell'operazione
                FeedbackController feedbackController = FeedbackController.getInstance();
                TranslationController translationController = TranslationController.getInstance();
                String message = translationController.translate("log.openedFileSystem") + " " + selectedFile.getName();
                feedbackController.appendMessage(message);

            } catch (IOException e) {
                // Gestione errore
                FeedbackController feedbackController = FeedbackController.getInstance();
                TranslationController translationController = TranslationController.getInstance();
                String errorMessage = translationController.translate("error.openFileSystem") + " " + e.getMessage();
                feedbackController.appendMessage(errorMessage);
            }
        }
    }
}
