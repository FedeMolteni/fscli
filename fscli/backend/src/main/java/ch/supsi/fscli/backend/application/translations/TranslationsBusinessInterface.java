package ch.supsi.fscli.backend.application.translations;

import java.util.List;

public interface TranslationsBusinessInterface {

    boolean isSupportedLanguageTag(String languageTag);

    boolean changeLanguage(String languageTag);

    String translate(String key);

    List<String> getSupportedLanguageTags();
}
