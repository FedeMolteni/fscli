package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.backend.application.PreferencesController;
import ch.supsi.fscli.backend.application.TranslationsController;
import ch.supsi.fscli.frontend.controller.FxmlViewLoader;
import ch.supsi.fscli.frontend.controller.PreferencesViewController;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.Locale;
import java.util.ResourceBundle;

public class PreferencesViewFxml {
    public void showDialog() {
        PreferencesViewController controller = new PreferencesViewController();
        PreferencesController preferencesController = PreferencesController.getInstance();

        FxmlViewLoader.getInstance().load(controller, "/preferences.fxml");

        // Get the ResourceBundle to translate the window title
        Locale currentLocale = Locale.forLanguageTag(preferencesController.getPreference("language-tag").toString());
        ResourceBundle bundle = ResourceBundle.getBundle("i18n.labels", currentLocale);

        // Create new window (Stage)
        Stage dialogStage = new Stage();
        dialogStage.setTitle(bundle.getString("menu.preferences.title"));
        dialogStage.initModality(Modality.APPLICATION_MODAL);

        // Create the Scene using the root node taken from the controller
        Scene scene = new Scene(controller.getRootNode());
        dialogStage.setScene(scene);

        // Pass the Stage to the controller so it can close itself
        controller.setDialogStage(dialogStage);

        // Show the window and wait
        dialogStage.showAndWait();
    }
}