package ch.supsi.fscli.frontend.controller;


import ch.supsi.fscli.frontend.model.TranslationsModel;
import ch.supsi.fscli.frontend.model.AbstractModelInterface;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

@Singleton
public class QuitController implements QuitInterface{
    private final TranslationsModel translationsController;
    private final PreferencesController preferencesController;

    @Inject
    public QuitController(TranslationsModel translationsController, PreferencesController preferencesController) {
        this.translationsController = translationsController;
        this.preferencesController = preferencesController;
    }

    @Override
    public void handleQuit(AbstractModelInterface model) {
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
            preferencesController.savePreferences();
            Platform.exit();
        }
    }
}
