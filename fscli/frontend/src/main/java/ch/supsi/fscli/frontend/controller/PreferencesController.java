package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.frontend.model.PreferencesModel;
import com.google.inject.Inject;
import com.google.inject.Singleton;

/**
 * Controller per la gestione delle preferenze.
 * Delega al PreferencesModel per le operazioni sulle preferenze.
 */
@Singleton
public class PreferencesController {

    private final PreferencesModel preferencesModel;

    @Inject
    public PreferencesController(PreferencesModel preferencesModel) {
        this.preferencesModel = preferencesModel;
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

