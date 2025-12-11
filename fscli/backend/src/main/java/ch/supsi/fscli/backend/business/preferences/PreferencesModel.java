package ch.supsi.fscli.backend.business.preferences;

import ch.supsi.fscli.backend.application.preferences.PreferencesBusinessInterface;
import ch.supsi.fscli.backend.business.port.PreferencesDataAccessInterface;
import com.google.inject.Inject;
import com.google.inject.Singleton;

import java.util.Properties;

@Singleton
public class PreferencesModel implements PreferencesBusinessInterface {

    private final PreferencesDataAccessInterface preferencesDao;

    private final Properties userPreferences;

    @Inject
    public PreferencesModel(PreferencesDataAccessInterface preferencesDao) {
        this.preferencesDao = preferencesDao;
        this.userPreferences = preferencesDao.getPreferences();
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
