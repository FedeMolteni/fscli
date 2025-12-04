package ch.supsi.fscli.backend.application.translations;


import ch.supsi.fscli.backend.business.port.TranslationsDataAccessInterface;
import ch.supsi.fscli.backend.business.translations.TranslationsModel;
import ch.supsi.fscli.backend.dataaccess.translations.TranslationsPropertiesDataAccess;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class TranslationsControllerTest {

    private static final TranslationsController translationsController = TranslationsController.getInstance();
    private static final TranslationsDataAccessInterface translationsDataAccessInterface = TranslationsPropertiesDataAccess.getInstance();
    private static final TranslationsModel translationsModel = TranslationsModel.getInstance();

    @Test
    void translateTest() {
        List<String> supportedLanguageTags = translationsDataAccessInterface.getSupportedLanguageTags();
        for (String language : supportedLanguageTags) {
            translationsModel.changeLanguage(language);

            Properties translations = translationsDataAccessInterface.getTranslations(Locale.forLanguageTag(language));
            translations.propertyNames().asIterator().forEachRemaining(propertyName -> {
                String expected = translations.getProperty((String) propertyName);
                assertEquals(expected, translationsController.translate((String) propertyName));
            });
        }
    }
}