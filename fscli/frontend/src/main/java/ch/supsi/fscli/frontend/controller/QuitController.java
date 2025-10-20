package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.backend.application.PreferencesController;
import ch.supsi.fscli.backend.application.TranslationsController;
import ch.supsi.fscli.frontend.model.AbstractModel;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class QuitController implements QuitInterface{
    private static QuitController instance;
    private final TranslationsController translationsController;
    // private final PreferencesController preferencesController;

    private QuitController() {
        this.translationsController = TranslationsController.getInstance();
        // this.preferencesController = PreferencesController.getInstance();
    }

    public static QuitController getInstance() {
        if (instance == null) {
            instance = new QuitController();
        }
        return instance;
    }

    @Override
    public void handleQuit(AbstractModel model) {
        // Testo localizzato
        String title = translationsController.translate("menu.quit.title");
        String header = translationsController.translate("menu.quit.header");
        String content = translationsController.translate("menu.quit.content");
        String yesLabel = translationsController.translate("menu.quit.yes");
        String noLabel = translationsController.translate("menu.quit.no");

        if (model != null && model.hasUnsavedChanges()) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(content);

            ButtonType yesButton = new ButtonType(yesLabel);
            ButtonType noButton = new ButtonType(noLabel);
            alert.getButtonTypes().setAll(yesButton, noButton);

            alert.showAndWait().ifPresent(response -> {
                if (response == yesButton) {
                    Platform.exit();
                } else {
                    alert.close();
                }
            });
        } else {
            Platform.exit();
        }
    }
}
