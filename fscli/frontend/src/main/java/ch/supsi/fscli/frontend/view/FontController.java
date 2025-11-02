package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.backend.application.PreferencesController;
import javafx.scene.Node;

public class FontController {

    private static FontController myself;

    public static FontController getInstance() {
        if (myself == null) {
            myself = new FontController();
        }
        return myself;
    }

    public void applyFont(Node node, String fontFamily, double fontSize) {
        if (node == null) {
            return;
        }

        String fontStyle = String.format("-fx-font-family: '%s'; -fx-font-size: %.1f;",
                fontFamily, fontSize);

        node.setStyle(fontStyle + node.getStyle());
    }

}
