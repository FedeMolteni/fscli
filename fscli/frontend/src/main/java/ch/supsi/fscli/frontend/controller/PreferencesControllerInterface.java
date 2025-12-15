package ch.supsi.fscli.frontend.controller;

/**
 * Interfaccia per il controller delle preferenze.
 */
public interface PreferencesControllerInterface {
    Object getPreference(String key);
    String getPreferenceAsString(String key, String defaultValue);
    void setPreference(String key, Object value);
    void savePreferences();
    String getCurrentLanguage();
    void notifyPreferencesCancelled();
}
