package ch.supsi.fscli.backend.application;

public interface PreferencesBusinessInterface {

    String getCurrentLanguage();

    Object getPreference(String key);

}
