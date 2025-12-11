package ch.supsi.fscli.backend.application.preferences;

import com.google.inject.Inject;

public class PreferencesController {

    private final PreferencesBusinessInterface preferencesModel;

    @Inject
    public PreferencesController(PreferencesBusinessInterface preferencesModel) {
        this.preferencesModel = preferencesModel;
    }

    /**
     * Return the value for the given key
     *
     * @param key
     * @return String
     */
    public Object getPreference(String key) {
        return this.preferencesModel.getPreference(key);
    }

    /**
     * Set the value for the given key and persist the changes.
     *
     * @param key
     * @param value
     */
    public void setPreference(String key, Object value) {
        this.preferencesModel.setPreference(key, value);
        this.preferencesModel.savePreferences();
    }

    public void savePreferences() {
        this.preferencesModel.savePreferences();
    }

}
