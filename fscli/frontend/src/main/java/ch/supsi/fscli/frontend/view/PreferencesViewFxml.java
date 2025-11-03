package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.backend.application.PreferencesController;
import ch.supsi.fscli.backend.application.TranslationsController;
import ch.supsi.fscli.frontend.controller.FxmlViewLoader;
import ch.supsi.fscli.frontend.controller.PreferencesViewController;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Spinner;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.Locale;
import java.util.ResourceBundle;

public class PreferencesViewFxml {

    @FXML
    private VBox rootPane;

    @FXML
    private ComboBox<String> languageComboBox;

    @FXML
    private Spinner<Integer> columnsSpinner;

    @FXML
    private Button saveButton;

    @FXML
    private Button cancelButton;

    private Stage dialogStage;
    private final PreferencesViewController preferencesController = new PreferencesViewController();
    private final PreferencesController backendPreferences = PreferencesController.getInstance();
    private final TranslationsController translationsController = TranslationsController.getInstance();

    public void showDialog() {
        FxmlViewLoader.getInstance().load(this, "/preferences.fxml");

        Locale currentLocale = Locale.forLanguageTag(backendPreferences.getPreference("language-tag").toString());
        ResourceBundle bundle = ResourceBundle.getBundle("i18n.labels", currentLocale);

        dialogStage = new Stage();
        dialogStage.setTitle(bundle.getString("menu.preferences.title"));
        dialogStage.initModality(Modality.APPLICATION_MODAL);

        Scene scene = new Scene(rootPane);
        dialogStage.setScene(scene);

        dialogStage.showAndWait();
    }

    // This method is called automatically because of the FXML annotation
    @FXML
    private void initialize() {
        languageComboBox.setItems(FXCollections.observableArrayList(
                translationsController.getSupportedLanguageTags()
        ));
        String currentLanguage = backendPreferences.getPreference("language-tag").toString();
        languageComboBox.setValue(currentLanguage);

        Object commandlineColumnsPref = backendPreferences.getPreference("commandline.columns");
        if (commandlineColumnsPref != null) {
            columnsSpinner.getValueFactory().setValue(Integer.parseInt(commandlineColumnsPref.toString()));
        }

        saveButton.setOnAction(e ->
                preferencesController.savePreferences(
                        languageComboBox.getValue(),
                        columnsSpinner.getValue(),
                        dialogStage
                )
        );

        cancelButton.setOnAction(e -> preferencesController.cancelPreferences(dialogStage));
    }
}