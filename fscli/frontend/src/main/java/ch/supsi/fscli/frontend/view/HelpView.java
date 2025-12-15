package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.controller.TranslationController;
import ch.supsi.fscli.frontend.model.InformationModel;
import com.google.inject.Inject;
import javafx.scene.control.Alert;

public class HelpView {

    private final InformationModel informationModel;
    private final TranslationController translationController;

    @Inject
    public HelpView(
            InformationModel informationModel,
            TranslationController translationController) {
        this.informationModel = informationModel;
        this.translationController = translationController;
    }

    public void showHelpDialog() {
        // Notifica observers che la finestra Help è stata aperta
        informationModel.notifyHelpDialogOpened();

        // Costruisce il contenuto localizzato
        StringBuilder content = new StringBuilder();
        content.append(translationController.translate("help.command.pwd")).append("\n");
        content.append(translationController.translate("help.command.touch")).append("\n");
        content.append(translationController.translate("help.command.mkdir")).append("\n");
        content.append(translationController.translate("help.command.cd")).append("\n");
        content.append(translationController.translate("help.command.rm")).append("\n");
        content.append(translationController.translate("help.command.rmdir")).append("\n");
        content.append(translationController.translate("help.command.mv")).append("\n");
        content.append(translationController.translate("help.command.ln")).append("\n");
        content.append(translationController.translate("help.command.ls")).append("\n");
        content.append(translationController.translate("help.command.clear")).append("\n");
        content.append(translationController.translate("help.command.help"));

        Alert help = new Alert(Alert.AlertType.INFORMATION);
        help.setTitle(translationController.translate("menu.help.help"));
        help.setHeaderText(translationController.translate("help.dialog.header"));
        help.setContentText(content.toString());

        help.showAndWait();

        System.out.println("HelpView: dialog shown and closed");
    }
}
