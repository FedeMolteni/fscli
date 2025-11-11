package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.backend.application.PreferencesController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;
import java.net.URL;
import java.util.Locale;
import java.util.ResourceBundle;

public class FxmlViewLoader {

    private static FxmlViewLoader myself;
    private final PreferencesController preferencesController;

    private FxmlViewLoader() {
        preferencesController = PreferencesController.getInstance();
    }

    public static FxmlViewLoader getInstance() {
        if (myself == null) {
            myself = new FxmlViewLoader();
        }
        return myself;
    }

    public Parent load(Object controller, String fxmlPath) {
        try {
            URL fxmlUrl = controller.getClass().getResource(fxmlPath);
            if (fxmlUrl == null) {
                throw new IOException("FXML file not found: " + fxmlPath);
            }

            FXMLLoader fxmlLoader = new FXMLLoader(fxmlUrl);

            // Set locale and resource bundle
            Locale currentLocale = Locale.forLanguageTag(preferencesController.getPreference("language-tag").toString());
            ResourceBundle bundle = ResourceBundle.getBundle("i18n.labels", currentLocale);
            fxmlLoader.setResources(bundle);
            fxmlLoader.setController(controller);

            return fxmlLoader.load();

        } catch (IOException e) {
            throw new RuntimeException("Error loading " + fxmlPath, e);
        }
    }
}
