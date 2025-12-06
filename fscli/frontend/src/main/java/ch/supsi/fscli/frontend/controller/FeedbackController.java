package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.frontend.view.FeedbackView;
import ch.supsi.fscli.frontend.view.LogViewFxml;

public class FeedbackController {

    private static FeedbackController myself;
    private final TranslationsController translations;
    private final FeedbackView feedbackView;

    private FeedbackController() {
        translations = TranslationsController.getInstance();
        feedbackView = LogViewFxml.getInstance();
    }

    public static FeedbackController getInstance() {
        if (myself == null) {
            myself = new FeedbackController();
        }
        return myself;
    }

    public void appendLocalizedMessage(String key) {
        String message = translations.translate(key);
        feedbackView.appendMessage(message);
    }

    /**
     * Aggiunge un messaggio diretto (non localizzato) alla view.
     *
     * @param message - il messaggio da visualizzare
     */
    public void appendMessage(String message) {
        feedbackView.appendMessage(message);
    }

}

