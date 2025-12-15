package ch.supsi.fscli.backend.application.translations;

import ch.supsi.fscli.backend.application.preferences.PreferencesBusinessInterface;
import com.google.inject.Inject;
import com.google.inject.Singleton;

import java.util.List;

@Singleton
public class TranslationsController implements TranslationsControllerInterface {

    private final TranslationsBusinessInterface translationsModel;

    private final PreferencesBusinessInterface preferencesModel;

    @Inject
    public TranslationsController(TranslationsBusinessInterface translationsModel, PreferencesBusinessInterface preferencesModel) {
        System.out.println("[DEBUG] Creating TranslationsController with DI");
        this.preferencesModel = preferencesModel;
        this.translationsModel = translationsModel;

        String currentLanguage = preferencesModel.getCurrentLanguage();
        System.out.println("[DEBUG] Current language from preferences: " + currentLanguage);
        this.translationsModel.changeLanguage(currentLanguage);
        System.out.println("[DEBUG] TranslationsController initialized");
    }

    /**
     * Translate the given key
     *
     * @param key
     *
     * @return String
     */
    @Override
    public String translate(String key) {
        return this.translationsModel.translate(key);
    }

    @Override
    public List<String> getSupportedLanguageTags() {
        return this.translationsModel.getSupportedLanguageTags();
    }

}
