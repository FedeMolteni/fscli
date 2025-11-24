package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.controller.FrontendPreferencesController;
import javafx.scene.control.TextArea;

public interface VisibleLinesConfigurable {

    String getVisibleLinesPreferenceKey();
    TextArea getTargetTextArea();

    default void applyVisibleLinesFromPreferences() {
        final int MIN_LINES = 3;
        var preferences = FrontendPreferencesController.getInstance();

        int visibleLines = MIN_LINES;
        Object pref = preferences.getPreference(getVisibleLinesPreferenceKey());

        if (pref != null) {
            try {
                visibleLines = Math.max(MIN_LINES, Integer.parseInt(pref.toString()));
            } catch (NumberFormatException ignored) {
                // fallback: lasciamo MIN_LINES
            }
        }

        getTargetTextArea().setPrefRowCount(visibleLines);
    }
}

