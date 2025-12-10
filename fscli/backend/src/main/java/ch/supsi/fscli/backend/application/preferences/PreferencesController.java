package ch.supsi.fscli.backend.application.preferences;

import ch.supsi.fscli.backend.business.preferences.PreferencesModel;

public class PreferencesController {

    private static PreferencesController myself;

    private final PreferencesBusinessInterface preferencesModel;

    protected PreferencesController() {
         this.preferencesModel = PreferencesModel.getInstance();
    }

    public static PreferencesController getInstance() {
        if (myself == null) {
            myself = new PreferencesController();
        }

        return myself;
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
