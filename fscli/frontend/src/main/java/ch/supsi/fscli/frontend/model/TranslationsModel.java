package ch.supsi.fscli.frontend.model;

import ch.supsi.fscli.frontend.controller.PreferencesController;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

import static java.util.ResourceBundle.Control.FORMAT_DEFAULT;

public class TranslationsModel {

    private static final String translationsResourceBundlePath = "i18n.labels";

    private static final String supportedLanguagesPath = "/supported-languages.properties";

    private final Properties translations;

    public static TranslationsModel myself;

    protected TranslationsModel() {
        translations = getTranslations(Locale.forLanguageTag(PreferencesController.getInstance().getCurrentLanguage()));
    }

    public static TranslationsModel getInstance() {
        if (myself == null) {
            myself = new TranslationsModel();
        }

        return myself;
    }

    public String translate(String key) {
        return this.translations.getProperty(key);
    }

    public List<String> getSupportedLanguageTags() {
        ArrayList<String> supportedLanguageTags = new ArrayList<>();

        Properties props = this.loadSupportedLanguageTags();
        for (Object key: props.keySet()) {
            supportedLanguageTags.add(props.getProperty((String)key));
        }

        // return
        return supportedLanguageTags;
    }

    private Properties loadSupportedLanguageTags() {
        Properties supportedLanguageTags = new Properties();
        try {
            InputStream supportedLanguageTagsStream = this.getClass().getResourceAsStream(supportedLanguagesPath);
            supportedLanguageTags.load(supportedLanguageTagsStream);

        } catch (IOException ignored) {
            ;
        }

        // return the properties object with the loaded preferences
        return supportedLanguageTags;
    }

    private Properties getTranslations(Locale locale) {
        final Properties translations = new Properties();
        ResourceBundle bundle;
        try {
            bundle = ResourceBundle.getBundle(
                    translationsResourceBundlePath,
                    locale,
                    ResourceBundle.Control.getNoFallbackControl(FORMAT_DEFAULT)
            );

        } catch (MissingResourceException mrex) {
            System.err.println("unsupported language tag..." + locale.toLanguageTag());

            List<String> supportedLanguageTags = this.getSupportedLanguageTags();
            String fallbackLanguageTag = supportedLanguageTags.get(0);
            System.err.println("falling back to..." + fallbackLanguageTag);

            bundle = ResourceBundle.getBundle(
                    translationsResourceBundlePath,
                    Locale.forLanguageTag(fallbackLanguageTag),
                    ResourceBundle.Control.getNoFallbackControl(FORMAT_DEFAULT)
            );
        }

        for (String key : bundle.keySet()) {
            translations.put(key, bundle.getString(key));
        }

        return translations;
    }

}
