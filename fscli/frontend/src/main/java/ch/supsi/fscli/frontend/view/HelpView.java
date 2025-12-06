package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.controller.TranslationController;
import ch.supsi.fscli.frontend.model.InformationModel;
import javafx.scene.control.Alert;

public class HelpView {

    public void showHelpDialog() {
        // Notifica observers che la finestra Help è stata aperta
        InformationModel.getInstance().notifyHelpDialogOpened();

        TranslationController translations = TranslationController.getInstance();

        // Costruisce il contenuto localizzato
        StringBuilder content = new StringBuilder();
        content.append(translations.translate("help.command.pwd")).append("\n");
        content.append(translations.translate("help.command.touch")).append("\n");
        content.append(translations.translate("help.command.mkdir")).append("\n");
        content.append(translations.translate("help.command.cd")).append("\n");
        content.append(translations.translate("help.command.rm")).append("\n");
        content.append(translations.translate("help.command.rmdir")).append("\n");
        content.append(translations.translate("help.command.mv")).append("\n");
        content.append(translations.translate("help.command.ln")).append("\n");
        content.append(translations.translate("help.command.ls")).append("\n");
        content.append(translations.translate("help.command.clear")).append("\n");
        content.append(translations.translate("help.command.help"));

        Alert help = new Alert(Alert.AlertType.INFORMATION);
        help.setTitle(translations.translate("menu.help.help"));
        help.setHeaderText(translations.translate("help.dialog.header"));
        help.setContentText(content.toString());

        help.showAndWait();

        System.out.println("HelpView: dialog shown and closed");
    }
}
