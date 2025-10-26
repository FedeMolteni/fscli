package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.backend.application.PreferencesController;
import ch.supsi.fscli.backend.application.TranslationsController;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class PreferencesViewController {
    @FXML
    private VBox rootPane;

    @FXML
    private ComboBox<String> languageComboBox;

    @FXML
    private Button saveButton;

    @FXML
    private Button cancelButton;

    private Stage dialogStage;
    private final PreferencesController preferencesController = PreferencesController.getInstance();
    private final TranslationsController translationsController = TranslationsController.getInstance();

    // Method called automatically after loading the FXML
    @FXML
    public void initialize() {
        // Popolate combobox with supported languages
        languageComboBox.setItems(FXCollections.observableArrayList(
                translationsController.getSupportedLanguageTags()
        ));

        // Set the current value
        String currentLanguage = preferencesController.getPreference("language-tag").toString();
        languageComboBox.setValue(currentLanguage);

        // Set the button actions
        saveButton.setOnAction(event -> handleSave());
        cancelButton.setOnAction(event -> handleCancel());
    }

    public VBox getRootNode() {
        return rootPane;
    }

    // Method to pass the Stage to the controller
    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    private void handleSave() {
        String selectedLanguage = languageComboBox.getValue();

        // Save the new preference using the backend controller
        preferencesController.setPreference("language-tag", selectedLanguage);

        // Notify the user that a restart is required
        showAlert(
                translationsController.translate("menu.restart.title"),
                translationsController.translate("menu.restart.header"),
                translationsController.translate("menu.restart.content")
        );

        dialogStage.close();
    }

    private void handleCancel() {
        dialogStage.close();
    }

    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}