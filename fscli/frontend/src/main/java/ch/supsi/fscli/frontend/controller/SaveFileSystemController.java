package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.backend.application.persistence.PersistanceControllerInterface;
import ch.supsi.fscli.backend.di.BackendInjector;
import ch.supsi.fscli.frontend.model.FileSystemModel;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

@Singleton
public class SaveFileSystemController implements SaveFileSystemControllerInterface {

    private final TranslationController translationsController;
    private final FileSystemModel fileSystemModel;
    private final FeedbackController feedbackController;
    private final PersistanceControllerInterface persistanceController;

    @Inject
    public SaveFileSystemController(
            TranslationController translationsController,
            FileSystemModel fileSystemModel,
            FeedbackController feedbackController) {
        this.translationsController = translationsController;
        this.fileSystemModel = fileSystemModel;
        this.feedbackController = feedbackController;
        this.persistanceController = BackendInjector.getInstance(PersistanceControllerInterface.class);
    }

    /**
     * Salva il filesystem. Se è già stato salvato prima, salva nello stesso file.
     * Altrimenti, chiama handleSaveAs per chiedere dove salvare.
     */
    @Override
    public void handleSave() {
        String currentPath = fileSystemModel.getCurrentFilePath();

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
    @Override
    public void handleSaveAs() {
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
        if (fileSystemModel.getCurrentFilePath() != null) {
            File currentFile = new File(fileSystemModel.getCurrentFilePath());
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
            // Salva il filesystem usando dependency injection
            persistanceController.saveFileSystem(filePath);

            // Aggiorna il percorso corrente
            fileSystemModel.setCurrentFilePath(filePath);

            // Resetta il flag delle modifiche non salvate
            fileSystemModel.setHasUnsavedChanges(false);

            // Log dell'operazione
            String message = translationsController.translate("log.savedFileSystem") + " " + new File(filePath).getName();
            feedbackController.appendMessage(message);

        } catch (IOException e) {
            // Gestione errore
            String errorMessage = translationsController.translate("error.saveFileSystem") + " " + e.getMessage();
            feedbackController.appendMessage(errorMessage);
        }
    }
}
