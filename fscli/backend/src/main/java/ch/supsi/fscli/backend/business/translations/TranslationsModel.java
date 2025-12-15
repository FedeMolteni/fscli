package ch.supsi.fscli.backend.business.translations;

import ch.supsi.fscli.backend.application.translations.TranslationsBusinessInterface;
import ch.supsi.fscli.backend.business.port.TranslationsDataAccessInterface;
import com.google.inject.Inject;
import com.google.inject.Singleton;

import java.util.List;
import java.util.Locale;
import java.util.Properties;

@Singleton
public class TranslationsModel implements TranslationsBusinessInterface {

    private final TranslationsDataAccessInterface translationsDao;

    private final List<String> supportedLanguageTags;

    private Properties translations;

    @Inject
    public TranslationsModel(TranslationsDataAccessInterface translationsDao) {
        this.translationsDao = translationsDao;
        this.supportedLanguageTags = translationsDao.getSupportedLanguageTags();
    }

    @Override
    public boolean isSupportedLanguageTag(String languageTag) {
        if (!this.supportedLanguageTags.contains(languageTag)) {
            return false;
        }

        return true;
    }

    @Override
    public boolean changeLanguage(String languageTag) {
        this.translations = translationsDao.getTranslations(Locale.forLanguageTag(languageTag));
        return this.translations != null;
    }

    @Override
    public String translate(String key) {
        String result = this.translations.getProperty(key);
        System.out.println("[DEBUG] translate() called - key: '" + key + "' -> value: '" + result + "'");
        System.out.println("[DEBUG] Total translations loaded: " + this.translations.size());
        if (result == null) {
            System.err.println("[DEBUG] Translation NOT FOUND for key: " + key);
        }
        return result;
    }

    @Override
    public List<String> getSupportedLanguageTags() {
        return this.supportedLanguageTags;
    }
}
