package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.frontend.model.PreferencesModel;

/**
 * Controller per la gestione delle preferenze.
 * Delega al PreferencesModel per le operazioni sulle preferenze.
 */
public class PreferencesController {

    private static PreferencesController instance;

    private final PreferencesModel preferencesModel;

    private PreferencesController() {
        this.preferencesModel = PreferencesModel.getInstance();
    }

    public static PreferencesController getInstance() {
        if (instance == null) {
            instance = new PreferencesController();
        }
        return instance;
    }

    public Object getPreference(String key) {
        return preferencesModel.getPreference(key);
    }

    public String getPreferenceAsString(String key, String defaultValue) {
        Object value = preferencesModel.getPreference(key);
        return value != null ? value.toString() : defaultValue;
    }

    public void setPreference(String key, Object value) {
        preferencesModel.setPreference(key, value);
    }

    /**
     * Salva le preferenze tramite il model.
     * Il model emetterà l'evento PREFERENCES_SAVED.
     */
    public void savePreferences() {
        preferencesModel.savePreferences();
    }

    public String getCurrentLanguage() {
        Object langTag = preferencesModel.getPreference("language-tag");
        return langTag != null ? langTag.toString() : "en-US";
    }

    /**
     * Notifica che l'utente ha annullato le modifiche alle preferenze.
     * Il model emetterà l'evento PREFERENCES_CANCELLED.
     */
    public void notifyPreferencesCancelled() {
        preferencesModel.notifyCancelled();
    }
}

