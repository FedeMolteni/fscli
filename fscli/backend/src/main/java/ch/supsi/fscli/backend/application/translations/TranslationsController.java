package ch.supsi.fscli.backend.application.translations;

import ch.supsi.fscli.backend.application.preferences.PreferencesBusinessInterface;
import ch.supsi.fscli.backend.business.preferences.PreferencesModel;
import ch.supsi.fscli.backend.business.translations.TranslationsModel;

import java.util.List;

public class TranslationsController {

    private static TranslationsController myself;

    private final TranslationsBusinessInterface translationsModel;

    private final PreferencesBusinessInterface preferencesModel;

    protected TranslationsController() {
        this.preferencesModel = PreferencesModel.getInstance();
        this.translationsModel = TranslationsModel.getInstance();

        String currentLanguage = preferencesModel.getCurrentLanguage();
        this.translationsModel.changeLanguage(currentLanguage);
    }

    public static TranslationsController getInstance() {
        if (myself == null) {
            myself = new TranslationsController();
        }

        return myself;
    }

    /**
     * Translate the given key
     *
     * @param key
     *
     * @return String
     */
    public String translate(String key) {
        return this.translationsModel.translate(key);
    }

    public List<String> getSupportedLanguageTags() {
        return this.translationsModel.getSupportedLanguageTags();
    }

}
