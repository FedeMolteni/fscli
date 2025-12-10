package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.backend.business.persistence.PersistanceModel;
import ch.supsi.fscli.frontend.model.FileSystemModel;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

public class SaveFileSystemController {

    private static SaveFileSystemController myself;
    private final TranslationController translationsController = TranslationController.getInstance();

    private SaveFileSystemController() {}

    public static SaveFileSystemController getInstance() {
        if (myself == null) {
            myself = new SaveFileSystemController();
        }
        return myself;
    }

    /**
     * Salva il filesystem. Se è già stato salvato prima, salva nello stesso file.
     * Altrimenti, chiama handleSaveAs per chiedere dove salvare.
     */
    public void handleSave() {
        FileSystemModel model = FileSystemModel.getInstance();
        String currentPath = model.getCurrentFilePath();

        if (currentPath != null) {
            // Salva direttamente nel file esistente
            saveToFile(currentPath);
        } else {
            // Prima volta che salva - chiedi dove salvare
            handleSaveAs();
        }
    }

    /**
     * Salva il filesystem chiedendo sempre dove salvare (Save As).
     */
    public void handleSaveAs() {
        FileSystemModel model = FileSystemModel.getInstance();

        // Crea il FileChooser
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(translationsController.translate("menu.saveAs.title"));

        // Imposta filtri per i file JSON
        FileChooser.ExtensionFilter jsonFilter = new FileChooser.ExtensionFilter(
            translationsController.translate("menu.saveAs.filter.json"), "*.json"
        );
        FileChooser.ExtensionFilter allFilter = new FileChooser.ExtensionFilter(
            translationsController.translate("menu.saveAs.filter.all"), "*.*"
        );
        fileChooser.getExtensionFilters().addAll(jsonFilter, allFilter);
        fileChooser.setSelectedExtensionFilter(jsonFilter);

        // Se c'è un percorso corrente, usa la stessa directory come default
        if (model.getCurrentFilePath() != null) {
            File currentFile = new File(model.getCurrentFilePath());
            if (currentFile.getParentFile() != null && currentFile.getParentFile().exists()) {
                fileChooser.setInitialDirectory(currentFile.getParentFile());
                fileChooser.setInitialFileName(currentFile.getName());
            }
        }

        // Mostra il dialogo Save
        File selectedFile = fileChooser.showSaveDialog(new Stage());

        // Se l'utente ha selezionato un file
        if (selectedFile != null) {
            String filePath = selectedFile.getAbsolutePath();

            // Assicurati che abbia estensione .json
            if (!filePath.toLowerCase().endsWith(".json")) {
                filePath += ".json";
            }

            saveToFile(filePath);
        }
    }

    /**
     * Salva il filesystem nel percorso specificato.
     *
     * @param filePath - percorso dove salvare il filesystem
     */
    private void saveToFile(String filePath) {
        try {
            FileSystemModel model = FileSystemModel.getInstance();
            PersistanceModel persistanceModel = PersistanceModel.getInstance();

            // Salva il filesystem
            persistanceModel.saveFileSystem(filePath);

            // Aggiorna il percorso corrente
            model.setCurrentFilePath(filePath);

            // Resetta il flag delle modifiche non salvate
            model.setHasUnsavedChanges(false);

            // Log dell'operazione
            FeedbackController feedbackController = FeedbackController.getInstance();
            String message = translationsController.translate("log.savedFileSystem") + " " + new File(filePath).getName();
            feedbackController.appendMessage(message);

        } catch (IOException e) {
            // Gestione errore
            FeedbackController feedbackController = FeedbackController.getInstance();
            String errorMessage = translationsController.translate("error.saveFileSystem") + " " + e.getMessage();
            feedbackController.appendMessage(errorMessage);
        }
    }
}
