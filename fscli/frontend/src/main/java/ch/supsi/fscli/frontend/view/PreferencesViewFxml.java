package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.controller.*;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class PreferencesViewFxml {

    @FXML private VBox rootPane;

    @FXML private ComboBox<String> languageComboBox;

    @FXML private ComboBox<String> logFontFamilyComboBox;
    @FXML private Spinner<Integer> logFontSizeSpinner;

    @FXML private ComboBox<String> commandlineFontFamilyComboBox;
    @FXML private Spinner<Integer> commandlineFontSizeSpinner;

    @FXML private ComboBox<String> outputFontFamilyComboBox;
    @FXML private Spinner<Integer> outputFontSizeSpinner;

    @FXML private Spinner<Integer> columnsSpinner;
    @FXML private Spinner<Integer> logLinesSpinner;
    @FXML private Spinner<Integer> outputLinesSpinner;

    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    private Stage dialogStage;

    private final PreferencesController preferencesController = PreferencesController.getInstance();
    private final TranslationController translationsController = TranslationController.getInstance();
    private final FeedbackController feedbackController = FeedbackController.getInstance();

    public void showDialog() {
        FxmlViewLoader.getInstance().load(this, "/preferences.fxml");

        dialogStage = new Stage();
        dialogStage.setTitle(translationsController.translate("menu.preferences.title"));
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.setScene(new Scene(rootPane));
        dialogStage.showAndWait();
    }

    @FXML
    private void initialize() {

        logFontSizeSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(10, 30, 14));
        commandlineFontSizeSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(10, 30, 14));
        outputFontSizeSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(10, 30, 14));

        columnsSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(10, 100, 50));
        logLinesSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(3, 30, 5));
        outputLinesSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(3, 30, 5));

        logFontSizeSpinner.setEditable(true);
        commandlineFontSizeSpinner.setEditable(true);
        outputFontSizeSpinner.setEditable(true);

        columnsSpinner.setEditable(true);
        logLinesSpinner.setEditable(true);
        outputLinesSpinner.setEditable(true);

        languageComboBox.setItems(FXCollections.observableArrayList(
                translationsController.getSupportedLanguageTags()
        ));
        languageComboBox.setValue(preferencesController.getCurrentLanguage());

        var families = FXCollections.observableArrayList(Font.getFamilies());

        logFontFamilyComboBox.setItems(families);
        commandlineFontFamilyComboBox.setItems(families);
        outputFontFamilyComboBox.setItems(families);

        logFontFamilyComboBox.setValue(
                preferencesController.getPreferenceAsString("log.font-family", "Arial")
        );
        commandlineFontFamilyComboBox.setValue(
                preferencesController.getPreferenceAsString("commandline.font-family", "Arial")
        );
        outputFontFamilyComboBox.setValue(
                preferencesController.getPreferenceAsString("output.font-family", "Arial")
        );

        logFontSizeSpinner.getValueFactory().setValue(
                Integer.parseInt(preferencesController.getPreferenceAsString("log.font-size", "14"))
        );
        commandlineFontSizeSpinner.getValueFactory().setValue(
                Integer.parseInt(preferencesController.getPreferenceAsString("commandline.font-size", "14"))
        );
        outputFontSizeSpinner.getValueFactory().setValue(
                Integer.parseInt(preferencesController.getPreferenceAsString("output.font-size", "14"))
        );

        columnsSpinner.getValueFactory().setValue(
                Integer.parseInt(preferencesController.getPreferenceAsString("commandline.columns", "50"))
        );
        logLinesSpinner.getValueFactory().setValue(
                Integer.parseInt(preferencesController.getPreferenceAsString("log.visible-lines", "5"))
        );
        outputLinesSpinner.getValueFactory().setValue(
                Integer.parseInt(preferencesController.getPreferenceAsString("output.visible-lines", "5"))
        );

        saveButton.setOnAction(e -> {
            preferencesController.setPreference("language-tag", languageComboBox.getValue());

            preferencesController.setPreference("log.font-family", logFontFamilyComboBox.getValue());
            preferencesController.setPreference("log.font-size", logFontSizeSpinner.getValue());

            preferencesController.setPreference("commandline.font-family", commandlineFontFamilyComboBox.getValue());
            preferencesController.setPreference("commandline.font-size", commandlineFontSizeSpinner.getValue());

            preferencesController.setPreference("output.font-family", outputFontFamilyComboBox.getValue());
            preferencesController.setPreference("output.font-size", outputFontSizeSpinner.getValue());

            preferencesController.setPreference("commandline.columns", columnsSpinner.getValue());
            preferencesController.setPreference("log.visible-lines", logLinesSpinner.getValue());
            preferencesController.setPreference("output.visible-lines", outputLinesSpinner.getValue());

            preferencesController.savePreferences();
            showRestartAlert();
            dialogStage.close();
        });

        cancelButton.setOnAction(e -> {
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
