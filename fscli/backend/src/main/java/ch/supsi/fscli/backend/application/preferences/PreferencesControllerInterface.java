package ch.supsi.fscli.backend.application.preferences;

/**
 * Interface for preferences controller operations.
 */
public interface PreferencesControllerInterface {

    /**
     * Gets a preference value.
     *
     * @param key the preference key
     * @return the preference value
     */
    Object getPreference(String key);

    /**
     * Sets a preference value and persists the changes.
     *
     * @param key the preference key
     * @param value the preference value
     */
    void setPreference(String key, Object value);

    /**
     * Saves all preferences to persistent storage.
     */
    void savePreferences();
}
