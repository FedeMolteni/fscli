package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.backend.application.TranslationsController;
import ch.supsi.fscli.frontend.controller.InformationController;
import javafx.scene.control.Alert;

import java.io.InputStream;
import java.util.Properties;

public class AboutView {
    private final InformationController informationController = InformationController.getInstance();
    public void showAboutDialog() {
        Properties props = new Properties();
        try (InputStream in = AboutView.class.getResourceAsStream("/application.properties")) {
            props.load(in);
        } catch (Exception e) {
            System.err.println("Error: could not load About Dialog!");
        }

        String name = props.getProperty("app.name", "N/A");
        String version = props.getProperty("app.version", "N/A");
        String backendVersion = informationController.getBackendVersion();
        String buildDate = props.getProperty("build.date", "N/A");
        String developers = props.getProperty("app.developers", "N/A");

        TranslationsController translations = TranslationsController.getInstance();

        Alert about = new Alert(Alert.AlertType.INFORMATION);
        about.setTitle(translations.translate("menu.about"));
        about.setHeaderText(name + " v" + version);
        about.setContentText(
                "\n\n" + translations.translate("based") + " " + backendVersion + " (backend)" +
                        "\n" + translations.translate("developed") + " " + developers +
                        "\n" + translations.translate("build") + " " + buildDate
        );

        about.showAndWait();
    }

}
