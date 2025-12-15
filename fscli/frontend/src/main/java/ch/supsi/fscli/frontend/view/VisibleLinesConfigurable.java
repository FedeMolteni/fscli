package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.controller.PreferencesController;
import ch.supsi.fscli.frontend.di.GuiceInjectorProvider;
import javafx.scene.control.TextArea;

public interface VisibleLinesConfigurable {

    String getVisibleLinesPreferenceKey();
    TextArea getTargetTextArea();

    default void applyVisibleLinesFromPreferences() {
        final int MIN_LINES = 3;
        // Use Guice to get PreferencesController instance
        var preferences = GuiceInjectorProvider.getInstance(PreferencesController.class);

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

