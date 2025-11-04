package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.backend.application.PreferencesController;
import javafx.scene.Node;

import java.util.Locale;

public final class FontController {

    private static final String DEFAULT_FONT_FAMILY = "Arial";
    private static final double DEFAULT_FONT_SIZE = 14.0;

    private FontController() {}

    public static void applyFont(Node node, String fontFamily, double fontSize) {
        if (node == null) {
            return;
        }

        // Use Locale.US to guarantee that decimal separator is a dot and not a comma
        String fontStyle = String.format(Locale.US, "-fx-font-family: '%s'; -fx-font-size: %.1f;",
                fontFamily, fontSize);

        // Apply CSS to node & children
        node.setStyle(fontStyle + node.getStyle());
    }

    /**
     * Tries to load viewName.font-family & viewName.font-size from user preferences file
     * then applies those values to the node
     * @param node
     * @param viewName
     */
    public static void applyFont(Node node, String viewName) {
        PreferencesController preferencesController = PreferencesController.getInstance();

        String fontFamily = DEFAULT_FONT_FAMILY;
        double fontSize = DEFAULT_FONT_SIZE;

        try {
            String fontFamilyPref = (String) preferencesController.getPreference(viewName + ".font-family");
            String fontSizePref = (String) preferencesController.getPreference(viewName + ".font-size");

            if (fontFamilyPref != null && !fontFamilyPref.isEmpty()) {
                fontFamily = fontFamilyPref;
            }

            if (fontSizePref != null) {
                fontSize = Double.parseDouble(fontSizePref);
            }
        } catch (NumberFormatException | ClassCastException | NullPointerException e) {
            System.err.println("Error while loading font for " + viewName + ". Fallback to default.");
            fontFamily = DEFAULT_FONT_FAMILY;
        }

        applyFont(node, fontFamily, fontSize);
    }

}
