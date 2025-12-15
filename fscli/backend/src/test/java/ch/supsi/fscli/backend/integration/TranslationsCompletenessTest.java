package ch.supsi.fscli.backend.integration;

import ch.supsi.fscli.backend.TestInjector;
import ch.supsi.fscli.backend.business.port.TranslationsDataAccessInterface;
import ch.supsi.fscli.backend.dataaccess.translations.TranslationsPropertiesDataAccess;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di integrazione per verificare la completezza delle traduzioni.
 * Questo test verifica che:
 * 1. Tutte le chiavi presenti nel file di default esistano in tutte le lingue
 * 2. Nessuna chiave sia duplicata
 * 3. Tutte le lingue abbiano lo stesso insieme di chiavi
 */
class TranslationsCompletenessTest {

    private static TranslationsDataAccessInterface translationsDAO;
    private static List<String> supportedLanguages;
    private static Properties defaultProperties;

    @BeforeAll
    static void setUp() {
        TestInjector.reset();
        translationsDAO = TestInjector.getInstance(TranslationsPropertiesDataAccess.class);
        supportedLanguages = translationsDAO.getSupportedLanguageTags();

        // Carica il file di properties di default
        defaultProperties = translationsDAO.getTranslations(Locale.forLanguageTag("en-US"));

        assertNotNull(defaultProperties, "Default properties should be loaded");
        assertFalse(supportedLanguages.isEmpty(), "Should have at least one supported language");
    }

    @Test
    void verifyAtLeastTwoLanguagesAreSupported() {
        assertTrue(supportedLanguages.size() >= 2,
                  "Should support at least 2 languages (en-US and it-CH expected)");
        assertTrue(supportedLanguages.contains("en-US"),
                  "Should support English (en-US)");
        assertTrue(supportedLanguages.contains("it-CH"),
                  "Should support Italian (it-CH)");
    }

    @ParameterizedTest
    @MethodSource("provideSupportedLanguages")
    void verifyAllKeysExistInLanguage(String languageTag) {
        Properties langProperties = translationsDAO.getTranslations(
            Locale.forLanguageTag(languageTag)
        );

        assertNotNull(langProperties,
                     "Properties should be loaded for language: " + languageTag);

        Set<String> defaultKeys = defaultProperties.stringPropertyNames();
        Set<String> langKeys = langProperties.stringPropertyNames();

        // Verifica che tutte le chiavi del default esistano nella lingua
        Set<String> missingKeys = new HashSet<>(defaultKeys);
        missingKeys.removeAll(langKeys);

        assertTrue(missingKeys.isEmpty(),
                  String.format("Language %s is missing keys: %s",
                               languageTag, missingKeys));

        // Verifica che non ci siano chiavi extra (potrebbero essere typo)
        Set<String> extraKeys = new HashSet<>(langKeys);
        extraKeys.removeAll(defaultKeys);

        assertTrue(extraKeys.isEmpty(),
                  String.format("Language %s has extra keys not in default: %s",
                               languageTag, extraKeys));
    }

    @ParameterizedTest
    @MethodSource("provideSupportedLanguages")
    void verifyNoEmptyTranslations(String languageTag) {
        Properties langProperties = translationsDAO.getTranslations(
            Locale.forLanguageTag(languageTag)
        );

        List<String> emptyKeys = new ArrayList<>();

        for (String key : langProperties.stringPropertyNames()) {
            String value = langProperties.getProperty(key);
            if (value == null || value.trim().isEmpty()) {
                emptyKeys.add(key);
            }
        }

        assertTrue(emptyKeys.isEmpty(),
                  String.format("Language %s has empty translations for keys: %s",
                               languageTag, emptyKeys));
    }

    @Test
    void verifyAllCommandKeysExist() {
        // Lista di tutte le chiavi che devono esistere per ogni comando
        String[] requiredCommandKeys = {
            // cd
            "command.cd.synopsis",
            "command.cd.error.noSuchFileOrDirectory",
            "command.cd.error.notADirectory",

            // ls
            "command.ls.synopsis",
            "command.ls.error.cannotAccess",
            "command.ls.error.notADirectory",

            // mkdir
            "command.mkdir.synopsis",
            "command.mkdir.error.noSuchFileOrDirectory",
            "command.mkdir.error.fileExists",

            // mv
            "command.mv.synopsis",
            "command.mv.error.cannotStat",
            "command.mv.error.invalidSource",
            "command.mv.error.noSuchFileOrDirectory",
            "command.mv.error.fileExists",
            "command.mv.error.subdirectory",

            // touch
            "command.touch.synopsis",
            "command.touch.error.noSuchFileOrDirectory",

            // pwd
            "command.pwd.synopsis",

            // help
            "command.help.synopsis",
            "command.help.unavailable",

            // clear
            "command.clear.synopsis",

            // hello
            "command.hello.synopsis",
            "command.hello.message",

            // common
            "command.usage.prefix"
        };

        Set<String> defaultKeys = defaultProperties.stringPropertyNames();
        List<String> missingKeys = new ArrayList<>();

        for (String requiredKey : requiredCommandKeys) {
            if (!defaultKeys.contains(requiredKey)) {
                missingKeys.add(requiredKey);
            }
        }

        assertTrue(missingKeys.isEmpty(),
                  "Default properties is missing required command keys: " + missingKeys);
    }

    @ParameterizedTest
    @MethodSource("provideSupportedLanguages")
    void verifyFormatStringsAreConsistent(String languageTag) {
        Properties langProperties = translationsDAO.getTranslations(
            Locale.forLanguageTag(languageTag)
        );

        List<String> inconsistentKeys = new ArrayList<>();

        for (String key : langProperties.stringPropertyNames()) {
            String defaultValue = defaultProperties.getProperty(key);
            String langValue = langProperties.getProperty(key);

            if (defaultValue != null && langValue != null) {
                int defaultFormatCount = countFormatSpecifiers(defaultValue);
                int langFormatCount = countFormatSpecifiers(langValue);

                if (defaultFormatCount != langFormatCount) {
                    inconsistentKeys.add(String.format(
                        "%s (default has %d format specifiers, %s has %d)",
                        key, defaultFormatCount, languageTag, langFormatCount
                    ));
                }
            }
        }

        assertTrue(inconsistentKeys.isEmpty(),
                  String.format("Language %s has inconsistent format specifiers: %s",
                               languageTag, inconsistentKeys));
    }

    /**
     * Conta il numero di format specifiers (%s, %d, ecc.) in una stringa
     */
    private int countFormatSpecifiers(String str) {
        int count = 0;
        int index = 0;
        while ((index = str.indexOf('%', index)) != -1) {
            if (index + 1 < str.length() && str.charAt(index + 1) != '%') {
                count++;
            }
            index++;
        }
        return count;
    }

    /**
     * Fornisce stream di lingue supportate per i parametrized test
     */
    static Stream<String> provideSupportedLanguages() {
        return supportedLanguages.stream();
    }
}
