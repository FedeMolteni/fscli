package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.backend.application.PreferencesController;
import ch.supsi.fscli.backend.application.TranslationsController;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class PreferencesViewController {
    private final PreferencesController backendPreferences = PreferencesController.getInstance();
    private final TranslationsController translationsController = TranslationsController.getInstance();

    public void savePreferences(String selectedLanguage, Integer selectedColumns, Stage dialogStage) {
        backendPreferences.setPreference("language-tag", selectedLanguage);
        backendPreferences.setPreference("commandline.columns", selectedColumns.toString());

        showRestartAlert();
        dialogStage.close();
    }

    public void cancelPreferences(Stage dialogStage) {
        dialogStage.close();
    }

    private void showRestartAlert() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(translationsController.translate("menu.restart.title"));
        alert.setHeaderText(translationsController.translate("menu.restart.header"));
        alert.setContentText(translationsController.translate("menu.restart.content"));
        alert.showAndWait();
    }
}