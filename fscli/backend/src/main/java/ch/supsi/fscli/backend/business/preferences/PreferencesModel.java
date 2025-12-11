package ch.supsi.fscli.backend.business.preferences;

import ch.supsi.fscli.backend.application.preferences.PreferencesBusinessInterface;
import ch.supsi.fscli.backend.dataaccess.preferences.PreferencesPropertiesDataAccess;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

public class PreferencesModel implements PreferencesBusinessInterface {

    private static PreferencesModel myself;

    private final ch.supsi.fscli.backend.business.port.PreferencesDataAccessInterface preferencesDao;

    private final Properties userPreferences;
    private final Properties defaultPreferences;

    protected PreferencesModel() {
        this.preferencesDao = PreferencesPropertiesDataAccess.getInstance();

        this.defaultPreferences = loadDefaultPreferences();

        Properties rawUserPreferences = preferencesDao.getPreferences();

        //Copia modificabile
        this.userPreferences = new Properties();
        if (rawUserPreferences != null) {
            this.userPreferences.putAll(rawUserPreferences);
        }

        validatePreferences();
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
        switch (key) {
            case PreferencesConstants.KEY_LANGUAGE -> validateLanguage();
            case PreferencesConstants.KEY_CMD_COLUMNS -> validateIntMin(PreferencesConstants.KEY_CMD_COLUMNS, 1);
            case PreferencesConstants.KEY_VISIBLE_LINES_OUTPUT -> validateIntMin(PreferencesConstants.KEY_VISIBLE_LINES_OUTPUT, 3);
            case PreferencesConstants.KEY_VISIBLE_LINES_LOG -> validateIntMin(PreferencesConstants.KEY_VISIBLE_LINES_LOG, 3);
            case PreferencesConstants.KEY_FONT_CMD_FAMILY -> validateNonEmptyString(PreferencesConstants.KEY_FONT_CMD_FAMILY);
            case PreferencesConstants.KEY_FONT_OUTPUT_FAMILY -> validateNonEmptyString(PreferencesConstants.KEY_FONT_OUTPUT_FAMILY);
            case PreferencesConstants.KEY_FONT_LOG_FAMILY -> validateNonEmptyString(PreferencesConstants.KEY_FONT_LOG_FAMILY);
            case PreferencesConstants.KEY_FONT_CMD_SIZE -> validateDoubleRange(PreferencesConstants.KEY_FONT_CMD_SIZE, 6, 72);
            case PreferencesConstants.KEY_FONT_OUTPUT_SIZE -> validateDoubleRange(PreferencesConstants.KEY_FONT_OUTPUT_SIZE, 6, 72);
            case PreferencesConstants.KEY_FONT_LOG_SIZE -> validateDoubleRange(PreferencesConstants.KEY_FONT_LOG_SIZE, 6, 72);
        }
    }

    public void savePreferences() {
        this.preferencesDao.savePreferences(this.userPreferences);
    }

    private Properties loadDefaultPreferences() {
        Properties defaults = new Properties();

        try (InputStream in = this.getClass().getResourceAsStream(
                PreferencesConstants.DEFAULT_PREFERENCES_RESOURCE_PATH)) {

            if (in != null) {
                defaults.load(in);
            } else {
                System.out.println("Default preferences file not found in classpath!");
            }

        } catch (IOException e) {
            System.out.println("Error loading default preferences.");
        }

        return defaults;
    }


    private void validatePreferences() {
        validateLanguage();

        validateIntMin(PreferencesConstants.KEY_CMD_COLUMNS, 1);

        validateIntMin(PreferencesConstants.KEY_VISIBLE_LINES_OUTPUT, 3);
        validateIntMin(PreferencesConstants.KEY_VISIBLE_LINES_LOG, 3);

        validateDoubleRange(PreferencesConstants.KEY_FONT_CMD_SIZE, 6.0, 72.0);
        validateDoubleRange(PreferencesConstants.KEY_FONT_OUTPUT_SIZE, 6.0, 72.0);
        validateDoubleRange(PreferencesConstants.KEY_FONT_LOG_SIZE, 6.0, 72.0);

        validateNonEmptyString(PreferencesConstants.KEY_FONT_CMD_FAMILY);
        validateNonEmptyString(PreferencesConstants.KEY_FONT_OUTPUT_FAMILY);
        validateNonEmptyString(PreferencesConstants.KEY_FONT_LOG_FAMILY);
    }


    private void copyDefaultValue(String key) {
        String def = defaultPreferences.getProperty(key);
        if (def != null) {
            userPreferences.setProperty(key, def);
        } else {
            userPreferences.remove(key);
        }
    }

    private void validateLanguage(){
        String current = userPreferences.getProperty(PreferencesConstants.KEY_LANGUAGE);

        if (current == null || current.isBlank()) {
            copyDefaultValue(PreferencesConstants.KEY_LANGUAGE);
            return;
        }

        Set<String> supported = loadSupportedLanguages();

        if (supported.isEmpty() || !supported.contains(current.trim())){
            copyDefaultValue(PreferencesConstants.KEY_LANGUAGE);
        }
    }

    private Set<String> loadSupportedLanguages() {
        Properties supported = new Properties();
        Set<String> result = new HashSet<>();

        try (InputStream in = this.getClass()
                .getResourceAsStream(PreferencesConstants.SUPPORTED_LANGUAGES_RESOURCE_PATH)) {

            if (in != null) {
                supported.load(in);

                for (Object value : supported.values()) {
                    if (value != null) {
                        String code = value.toString().trim();
                        if (!code.isEmpty()) {
                            result.add(code);
                        }
                    }
                }
            } else {
                System.out.println("supported-languages.properties not found on classpath");
            }

        } catch (java.io.IOException e) {
            System.out.println("Error loading supported languages.");
        }

        return result;
    }

    private void validateIntMin(String key, int min) {
        String raw = userPreferences.getProperty(key);

        if (raw == null) {
            copyDefaultValue(key);
            return;
        }

        try {
            int value = Integer.parseInt(raw.trim());
            if (value < min) {
                copyDefaultValue(key);
            }
        } catch (NumberFormatException e) {
            copyDefaultValue(key);
        }
    }

    private void validateDoubleRange(String key, double min, double max) {
        String raw = userPreferences.getProperty(key);

        if (raw == null) {
            copyDefaultValue(key);
            return;
        }

        try {
            double value = Double.parseDouble(raw.trim());
            if (value < min || value > max) {
                copyDefaultValue(key);
            }
        } catch (NumberFormatException e) {
            copyDefaultValue(key);
        }
    }

    private void validateNonEmptyString(String key) {
        String raw = userPreferences.getProperty(key);

        if (raw == null || raw.isBlank()) {
            copyDefaultValue(key);
        }
    }

}
