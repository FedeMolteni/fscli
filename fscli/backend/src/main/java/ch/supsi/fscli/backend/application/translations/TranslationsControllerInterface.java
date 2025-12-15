package ch.supsi.fscli.backend.application.translations;

import java.util.List;

/**
 * Interface for translations controller operations.
 */
public interface TranslationsControllerInterface {

    /**
     * Translates a key to the current language.
     *
     * @param key the translation key
     * @return the translated string
     */
    String translate(String key);

    /**
     * Gets the list of supported language tags.
     *
     * @return list of supported language tags
     */
    List<String> getSupportedLanguageTags();
}
