package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.backend.application.TranslationsController;
import java.util.List;

public class FrontendTranslationController implements EventHandler {

    private static FrontendTranslationController instance;

    private final TranslationsController backendTranslations;

    private FrontendTranslationController() {
        this.backendTranslations = TranslationsController.getInstance();
    }

    public static FrontendTranslationController getInstance() {
        if (instance == null) {
            instance = new FrontendTranslationController();
        }
        return instance;
    }

    /**
     * Traduce la chiave data usando il controller del backend.
     * @param key la chiave di traduzione
     * @return la stringa tradotta
     */
    public String translate(String key) {
        return backendTranslations.translate(key);
    }

    /**
     * Ottiene la lista dei tag di lingua supportati dal backend.
     * @return una lista di stringhe (es. "en-US", "it-CH")
     */
    public List<String> getSupportedLanguageTags() {
        return backendTranslations.getSupportedLanguageTags();
    }
}