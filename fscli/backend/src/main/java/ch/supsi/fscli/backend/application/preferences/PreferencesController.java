package ch.supsi.fscli.backend.application.preferences;

import com.google.inject.Inject;

public class PreferencesController implements PreferencesControllerInterface {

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
    @Override
    public Object getPreference(String key) {
        return this.preferencesModel.getPreference(key);
    }

    /**
     * Set the value for the given key and persist the changes.
     *
     * @param key
     * @param value
     */
    @Override
    public void setPreference(String key, Object value) {
        this.preferencesModel.setPreference(key, value);
        this.preferencesModel.savePreferences();
    }

    @Override
    public void savePreferences() {
        this.preferencesModel.savePreferences();
    }

}
