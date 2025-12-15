package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.controller.InformationController;
import ch.supsi.fscli.frontend.controller.TranslationController;
import ch.supsi.fscli.frontend.model.InformationModel;
import com.google.inject.Inject;
import javafx.scene.control.Alert;

import java.io.InputStream;
import java.util.Properties;

public class AboutView {
    private final InformationController informationController;
    private final InformationModel informationModel;
    private final TranslationController translationController;

    @Inject
    public AboutView(
            InformationController informationController,
            InformationModel informationModel,
            TranslationController translationController) {
        this.informationController = informationController;
        this.informationModel = informationModel;
        this.translationController = translationController;
    }

    public void showAboutDialog() {
        // Notifica observers che la finestra About è stata aperta
        informationModel.notifyAboutDialogOpened();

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

        Alert about = new Alert(Alert.AlertType.INFORMATION);
        about.setTitle(translationController.translate("menu.about"));
        about.setHeaderText(name + " v" + version);
        about.setContentText(
                "\n\n" + translationController.translate("based") + " " + backendVersion + " (backend)" +
                        "\n" + translationController.translate("developed") + " " + developers +
                        "\n" + translationController.translate("build") + " " + buildDate
        );

        about.showAndWait();

        System.out.println("AboutView: dialog shown and closed");
    }

}
