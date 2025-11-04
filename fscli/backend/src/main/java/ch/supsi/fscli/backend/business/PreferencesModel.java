package ch.supsi.fscli.backend.business;

import ch.supsi.fscli.backend.application.PreferencesBusinessInterface;
import ch.supsi.fscli.backend.dataaccess.PreferencesPropertiesDataAccess;

import java.util.Properties;

public class PreferencesModel implements PreferencesBusinessInterface {

    private static PreferencesModel myself;

    private final PreferencesDataAccessInterface preferencesDao;

    private final Properties userPreferences;

    protected PreferencesModel() {
        this.preferencesDao = PreferencesPropertiesDataAccess.getInstance();
        this.userPreferences = preferencesDao.getPreferences();
    }

    public static PreferencesModel getInstance() {
        if (myself == null) {
            myself = new PreferencesModel();
        }

        return myself;
    }

    @Override
    public String getCurrentLanguage() {
        return userPreferences.getProperty("language-tag");
    }

    @Override
    public Object getPreference(String key) {
        if (key == null || key.isEmpty()) {
            return null;
        }

        if (userPreferences == null) {
            return null;
        }

        return userPreferences.get(key);
    }

    @Override
    public void setPreference(String key, Object value) {
        if (key == null || key.isEmpty() || value == null) {
            return;
        }
        this.userPreferences.setProperty(key, value.toString());
        // non salva qui
    }

    public void savePreferences() {
        this.preferencesDao.savePreferences(this.userPreferences);
    }

}
