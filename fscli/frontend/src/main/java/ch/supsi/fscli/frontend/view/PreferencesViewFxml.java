package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.backend.application.PreferencesController;
import ch.supsi.fscli.backend.application.TranslationsController;
import ch.supsi.fscli.frontend.controller.FxmlViewLoader;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Spinner;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class PreferencesViewFxml {

    @FXML
    private VBox rootPane;

    @FXML
    private ComboBox<String> languageComboBox;

    @FXML
    private ComboBox<String> logFontFamilyComboBox;

    @FXML
    private Spinner<Integer> logFontSizeSpinner;

    @FXML
    private Spinner<Integer> columnsSpinner;

    @FXML
    private Button saveButton;

    @FXML
    private Button cancelButton;

    private Stage dialogStage;
    private final PreferencesController backendPreferences = PreferencesController.getInstance();
    private final TranslationsController translationsController = TranslationsController.getInstance();

    public void showDialog() {
        FxmlViewLoader.getInstance().load(this, "/preferences.fxml");

        dialogStage = new Stage();
        dialogStage.setTitle(translationsController.translate("menu.preferences.title"));
        dialogStage.initModality(Modality.APPLICATION_MODAL);

        Scene scene = new Scene(rootPane);
        dialogStage.setScene(scene);

        dialogStage.showAndWait();
    }

    // This method is called automatically because of the FXML annotation
    @FXML
    private void initialize() {
        // Language
        languageComboBox.setItems(FXCollections.observableArrayList(
                translationsController.getSupportedLanguageTags()
        ));
        String currentLanguage = backendPreferences.getPreference("language-tag").toString();
        languageComboBox.setValue(currentLanguage);

        // Log Area Font Family
        logFontFamilyComboBox.setItems(FXCollections.observableArrayList(Font.getFamilies()));
        Object currentFontPref = backendPreferences.getPreference("log.font-family");
        String currentFont = (currentFontPref != null) ? currentFontPref.toString() : "Arial"; // Default
        logFontFamilyComboBox.setValue(currentFont);

        // Log Area Font Size
        Object logFontSizePref = backendPreferences.getPreference("log.font-size");
        if (logFontSizePref != null) {
            logFontSizeSpinner.getValueFactory().setValue(Integer.parseInt(logFontSizePref.toString()));
        }

        // Columns
        Object commandlineColumnsPref = backendPreferences.getPreference("commandline.columns");
        if (commandlineColumnsPref != null) {
            columnsSpinner.getValueFactory().setValue(Integer.parseInt(commandlineColumnsPref.toString()));
        }

        // Save button
        saveButton.setOnAction(e -> {
            backendPreferences.setPreference("language-tag", languageComboBox.getValue());
            backendPreferences.setPreference("log.font-family", logFontFamilyComboBox.getValue());
            backendPreferences.setPreference("log.font-size", logFontSizeSpinner.getValue());
            backendPreferences.setPreference("commandline.columns", columnsSpinner.getValue());

            showRestartAlert();
            dialogStage.close();
        });

        // Cancel button
        cancelButton.setOnAction(e -> dialogStage.close());
    }

    private void showRestartAlert() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(translationsController.translate("menu.restart.title"));
        alert.setHeaderText(translationsController.translate("menu.restart.header"));
        alert.setContentText(translationsController.translate("menu.restart.content"));
        alert.showAndWait();
    }
    
}