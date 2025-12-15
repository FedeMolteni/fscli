package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.frontend.model.TranslationsModel;
import com.google.inject.Inject;
import com.google.inject.Singleton;

import java.util.List;

@Singleton
public class TranslationController implements TranslationControllerInterface {

    private final TranslationsModel translationsModel;

    @Inject
    public TranslationController(TranslationsModel translationsModel) {
        this.translationsModel = translationsModel;
    }

    @Override
    public String translate(String key) {
        return translationsModel.translate(key);
    }

    @Override
    public List<String> getSupportedLanguageTags() {
        return translationsModel.getSupportedLanguageTags();
    }
}