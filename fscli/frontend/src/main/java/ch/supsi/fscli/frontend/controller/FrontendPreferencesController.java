package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.backend.application.PreferencesController;
import ch.supsi.fscli.backend.application.TranslationsController;

public class FrontendPreferencesController {

    private static FrontendPreferencesController instance;

    private final PreferencesController backendPreferences;
    private final TranslationsController translationsController;

    private FrontendPreferencesController() {
        this.backendPreferences = PreferencesController.getInstance();
        this.translationsController = TranslationsController.getInstance();
    }

    public static FrontendPreferencesController getInstance() {
        if (instance == null) {
            instance = new FrontendPreferencesController();
        }
        return instance;
    }

    public Object getPreference(String key) {
        return backendPreferences.getPreference(key);
    }

    public String getPreferenceAsString(String key, String defaultValue) {
        Object value = backendPreferences.getPreference(key);
        return value != null ? value.toString() : defaultValue;
    }

    public void setPreference(String key, Object value) {
        backendPreferences.setPreference(key, value);
    }

    public void savePreferences() {
        backendPreferences.savePreferences();
    }

    //TODO inviare a feedbackController public void publishPreferenceSavedFeedback() {
}

