package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.frontend.model.AbstractModel;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class QuitController implements QuitInterface{
    private static QuitController instance;

    private QuitController() {}

    public static QuitController getInstance() {
        if (instance == null) {
            instance = new QuitController();
        }
        return instance;
    }

    @Override
    public void handleQuit(AbstractModel model) {
        if (model != null && model.hasUnsavedChanges()) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Conferma uscita");
            alert.setHeaderText("Ci sono modifiche non salvate");
            alert.setContentText("Sei sicuro di voler uscire senza salvare?");

            ButtonType yesButton = new ButtonType("Sì");
            ButtonType noButton = new ButtonType("No");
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
