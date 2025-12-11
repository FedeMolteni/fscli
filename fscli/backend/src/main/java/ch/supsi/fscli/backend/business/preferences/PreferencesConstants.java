package ch.supsi.fscli.backend.business.preferences;

/**
 * Costanti condivise per la gestione delle preferenze utente.
 * Utilizzate sia dal DataAccess che dai test per garantire consistenza.
 */
public final class PreferencesConstants {

    // Previene l'istanziazione
    private PreferencesConstants() {
        throw new AssertionError("Utility class - do not instantiate");
    }

    /**
     * Nome della directory delle preferenze nella home dell'utente.
     * Path completo: ~/.fscli/
     */
    public static final String PREFERENCES_DIRECTORY = ".fscli";

    /**
     * Nome del file delle preferenze.
     * Path completo: ~/.fscli/preferences.properties
     */
    public static final String PREFERENCES_FILENAME = "preferences.properties";

    /**
     * Path al file delle preferenze di default nel classpath.
     * Usato per inizializzare le preferenze la prima volta.
     */
    public static final String DEFAULT_PREFERENCES_RESOURCE_PATH = "/default-user-preferences.properties";
    public static final String SUPPORTED_LANGUAGES_RESOURCE_PATH = "/supported-languages.properties";

    public static final String KEY_LANGUAGE = "language-tag";

    public static final String KEY_CMD_COLUMNS = "commandline.columns";

    public static final String KEY_VISIBLE_LINES_OUTPUT = "output.visible-lines";
    public static final String KEY_VISIBLE_LINES_LOG    = "log.visible-lines";

    public static final String KEY_FONT_CMD_FAMILY   = "commandline.font-family";
    public static final String KEY_FONT_CMD_SIZE     = "commandline.font-size";
    public static final String KEY_FONT_OUTPUT_FAMILY= "output.font-family";
    public static final String KEY_FONT_OUTPUT_SIZE  = "output.font-size";
    public static final String KEY_FONT_LOG_FAMILY   = "log.font-family";
    public static final String KEY_FONT_LOG_SIZE     = "log.font-size";

    /**
     * Ritorna il path completo della directory delle preferenze.
     *
     * @return Path completo: [user.home]/.fscli
     */
    public static String getPreferencesDirectoryPath() {
        return System.getProperty("user.home") + "/" + PREFERENCES_DIRECTORY;
    }

    /**
     * Ritorna il path completo del file delle preferenze.
     *
     * @return Path completo: [user.home]/.fscli/preferences.properties
     */
    public static String getPreferencesFilePath() {
        return getPreferencesDirectoryPath() + "/" + PREFERENCES_FILENAME;
    }
}
