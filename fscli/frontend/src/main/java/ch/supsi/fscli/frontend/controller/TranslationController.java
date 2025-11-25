package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.frontend.model.TranslationsModel;

import java.util.List;

public class TranslationController {

    private static TranslationController instance;

    private final TranslationsModel translationsModel;

    private TranslationController() {
        this.translationsModel = TranslationsModel.getInstance();
    }

    public static TranslationController getInstance() {
        if (instance == null) {
            instance = new TranslationController();
        }
        return instance;
    }

    public String translate(String key) {
        return translationsModel.translate(key);
    }

    public List<String> getSupportedLanguageTags() {
        return translationsModel.getSupportedLanguageTags();
    }
}