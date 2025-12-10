package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.controller.PreferencesController;
import ch.supsi.fscli.frontend.controller.TranslationController;
import ch.supsi.fscli.frontend.controller.FeedbackController;
import ch.supsi.fscli.frontend.controller.FxmlViewLoader;
import com.google.inject.Inject;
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
    private final PreferencesController preferencesController;
    private final TranslationController translationsController;
    private final FeedbackController feedbackController;
    private final FxmlViewLoader fxmlViewLoader;

    // Valori originali per tracciare i cambiamenti
    private String originalLanguage;
    private String originalFontFamily;
    private Integer originalFontSize;
    private Integer originalColumns;
    private Integer originalLogLines;
    private Integer originalOutputLines;

    @Inject
    public PreferencesViewFxml(
            PreferencesController preferencesController,
            TranslationController translationsController,
            FeedbackController feedbackController,
            FxmlViewLoader fxmlViewLoader) {
        this.preferencesController = preferencesController;
        this.translationsController = translationsController;
        this.feedbackController = feedbackController;
        this.fxmlViewLoader = fxmlViewLoader;
    }

    public void showDialog() {
        fxmlViewLoader.load(this, "/preferences.fxml");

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
        String currentLanguage = preferencesController.getPreference("language-tag").toString();
        languageComboBox.setValue(currentLanguage);
        originalLanguage = currentLanguage;

        // Log Area Font Family
        logFontFamilyComboBox.setItems(FXCollections.observableArrayList(Font.getFamilies()));
        Object currentFontPref = preferencesController.getPreference("log.font-family");
        String currentFont = (currentFontPref != null) ? currentFontPref.toString() : "Arial"; // Default
        logFontFamilyComboBox.setValue(currentFont);
        originalFontFamily = currentFont;

        // Log Area Font Size
        Object logFontSizePref = preferencesController.getPreference("log.font-size");
        if (logFontSizePref != null) {
            originalFontSize = Integer.parseInt(logFontSizePref.toString());
            logFontSizeSpinner.getValueFactory().setValue(originalFontSize);
        }

        // Columns
        Object commandlineColumnsPref = preferencesController.getPreference("commandline.columns");
        if (commandlineColumnsPref != null) {
            originalColumns = Integer.parseInt(commandlineColumnsPref.toString());
            columnsSpinner.getValueFactory().setValue(originalColumns);
        }

        // Log visible lines (minimo 3)
        Object logLinesPref = preferencesController.getPreference("log.visible-lines");
        if (logLinesPref != null) {
            originalLogLines = Math.max(3, Integer.parseInt(logLinesPref.toString()));
            logLinesSpinner.getValueFactory().setValue(originalLogLines);
        }

        // Output visible lines (minimo 3)
        Object outputLinesPref = preferencesController.getPreference("output.visible-lines");
        if (outputLinesPref != null) {
            originalOutputLines = Math.max(3, Integer.parseInt(outputLinesPref.toString()));
            outputLinesSpinner.getValueFactory().setValue(originalOutputLines);
        }

        // Save button
        saveButton.setOnAction(e -> {
            // Ottieni i valori attuali dalla UI
            String newLanguage = languageComboBox.getValue();
            String newFontFamily = logFontFamilyComboBox.getValue();
            Integer newFontSize = logFontSizeSpinner.getValue();
            Integer newColumns = columnsSpinner.getValue();
            int newLogLines = Math.max(3, logLinesSpinner.getValue());
            int newOutputLines = Math.max(3, outputLinesSpinner.getValue());

            // Confronta e stampa i cambiamenti
            String preferenceChangedLabel = translationsController.translate("preference.changed");

            if (!newLanguage.equals(originalLanguage)) {
                feedbackController.appendMessage(
                    preferenceChangedLabel + " language-tag: " + originalLanguage + " → " + newLanguage
                );
            }

            if (!newFontFamily.equals(originalFontFamily)) {
                feedbackController.appendMessage(
                    preferenceChangedLabel + " log.font-family: " + originalFontFamily + " → " + newFontFamily
                );
            }

            if (!newFontSize.equals(originalFontSize)) {
                feedbackController.appendMessage(
                    preferenceChangedLabel + " log.font-size: " + originalFontSize + " → " + newFontSize
                );
            }

            if (!newColumns.equals(originalColumns)) {
                feedbackController.appendMessage(
                    preferenceChangedLabel + " commandline.columns: " + originalColumns + " → " + newColumns
                );
            }

            if (!Integer.valueOf(newLogLines).equals(originalLogLines)) {
                feedbackController.appendMessage(
                    preferenceChangedLabel + " log.visible-lines: " + originalLogLines + " → " + newLogLines
                );
            }

            if (!Integer.valueOf(newOutputLines).equals(originalOutputLines)) {
                feedbackController.appendMessage(
                    preferenceChangedLabel + " output.visible-lines: " + originalOutputLines + " → " + newOutputLines
                );
            }

            // Salva le nuove preferenze
            preferencesController.setPreference("language-tag", newLanguage);
            preferencesController.setPreference("log.font-family", newFontFamily);
            preferencesController.setPreference("log.font-size", newFontSize);
            preferencesController.setPreference("commandline.columns", newColumns);
            preferencesController.setPreference("log.visible-lines", newLogLines);
            preferencesController.setPreference("output.visible-lines", newOutputLines);

            preferencesController.savePreferences();

            showRestartAlert();
            dialogStage.close();
        });


        // Cancel button
        cancelButton.setOnAction(e -> {
            // Notifica che l'utente ha annullato le modifiche
            preferencesController.notifyPreferencesCancelled();
            dialogStage.close();
        });
    }

    private void showRestartAlert() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(translationsController.translate("menu.restart.title"));
        alert.setHeaderText(translationsController.translate("menu.restart.header"));
        alert.setContentText(translationsController.translate("menu.restart.content"));
        alert.showAndWait();
    }
    
}