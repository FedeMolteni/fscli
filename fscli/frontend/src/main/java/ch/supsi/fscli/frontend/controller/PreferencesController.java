package ch.supsi.fscli.frontend.controller;

public class PreferencesController {

    private static PreferencesController instance;

    private final ch.supsi.fscli.backend.application.preferences.PreferencesController backendPreferences;

    private PreferencesController() {
        this.backendPreferences = ch.supsi.fscli.backend.application.preferences.PreferencesController.getInstance();
    }

    public static PreferencesController getInstance() {
        if (instance == null) {
            instance = new PreferencesController();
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

    public String getCurrentLanguage() {
        return backendPreferences.getPreference("language-tag").toString();
    }

    //TODO inviare a feedbackController public void publishPreferenceSavedFeedback() {
}

