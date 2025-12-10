package ch.supsi.fscli.backend.business.port;

import java.util.Properties;

public interface PreferencesDataAccessInterface {

    Properties getPreferences();
    void savePreferences(Properties preferences);
}
