package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.controller.FrontendPreferencesController;
import ch.supsi.fscli.frontend.controller.FrontendTranslationController;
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
    private Spinner<Integer> logLinesSpinner;

    @FXML
    private Spinner<Integer> outputLinesSpinner;

    @FXML
    private Button saveButton;

    @FXML
    private Button cancelButton;

    private Stage dialogStage;
    private final FrontendPreferencesController frontendPreferencesController = FrontendPreferencesController.getInstance();
    private final FrontendTranslationController translationsController = FrontendTranslationController.getInstance();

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
        String currentLanguage = frontendPreferencesController.getPreference("language-tag").toString();
        languageComboBox.setValue(currentLanguage);

        // Log Area Font Family
        logFontFamilyComboBox.setItems(FXCollections.observableArrayList(Font.getFamilies()));
        Object currentFontPref = frontendPreferencesController.getPreference("log.font-family");
        String currentFont = (currentFontPref != null) ? currentFontPref.toString() : "Arial"; // Default
        logFontFamilyComboBox.setValue(currentFont);

        // Log Area Font Size
        Object logFontSizePref = frontendPreferencesController.getPreference("log.font-size");
        if (logFontSizePref != null) {
            logFontSizeSpinner.getValueFactory().setValue(Integer.parseInt(logFontSizePref.toString()));
        }

        // Columns
        Object commandlineColumnsPref = frontendPreferencesController.getPreference("commandline.columns");
        if (commandlineColumnsPref != null) {
            columnsSpinner.getValueFactory().setValue(Integer.parseInt(commandlineColumnsPref.toString()));
        }

        // Log visible lines (minimo 3)
        Object logLinesPref = frontendPreferencesController.getPreference("log.visible-lines");
        if (logLinesPref != null) {
            logLinesSpinner.getValueFactory().setValue(
                    Math.max(3, Integer.parseInt(logLinesPref.toString()))
            );
        }

        // Output visible lines (minimo 3)
        Object outputLinesPref = frontendPreferencesController.getPreference("output.visible-lines");
        if (outputLinesPref != null) {
            outputLinesSpinner.getValueFactory().setValue(
                    Math.max(3, Integer.parseInt(outputLinesPref.toString()))
            );
        }

        // Save button
        saveButton.setOnAction(e -> {
            frontendPreferencesController.setPreference("language-tag", languageComboBox.getValue());
            frontendPreferencesController.setPreference("log.font-family", logFontFamilyComboBox.getValue());
            frontendPreferencesController.setPreference("log.font-size", logFontSizeSpinner.getValue());
            frontendPreferencesController.setPreference("commandline.columns", columnsSpinner.getValue());

            int logLines = Math.max(3, logLinesSpinner.getValue());
            int outputLines = Math.max(3, outputLinesSpinner.getValue());

            frontendPreferencesController.setPreference("log.visible-lines", logLines);
            frontendPreferencesController.setPreference("output.visible-lines", outputLines);

            frontendPreferencesController.savePreferences();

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