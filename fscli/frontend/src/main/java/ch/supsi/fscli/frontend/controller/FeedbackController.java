package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.frontend.model.TranslationsModel;
import ch.supsi.fscli.frontend.view.FeedbackView;
import ch.supsi.fscli.frontend.view.LogViewFxml;
import com.google.inject.Inject;
import com.google.inject.Singleton;

@Singleton
public class FeedbackController implements FeedbackControllerInterface {

    private final TranslationsModel translations;
    private final FeedbackView feedbackView;

    @Inject
    public FeedbackController(TranslationsModel translations, LogViewFxml feedbackView) {
        this.translations = translations;
        this.feedbackView = feedbackView;
    }

    @Override
    public void appendLocalizedMessage(String key) {
        String message = translations.translate(key);
        feedbackView.appendMessage(message);
    }

    /**
     * Aggiunge un messaggio diretto (non localizzato) alla view.
     *
     * @param message - il messaggio da visualizzare
     */
    @Override
    public void appendMessage(String message) {
        feedbackView.appendMessage(message);
    }

}

