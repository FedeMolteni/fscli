package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.backend.application.TranslationsController;
import ch.supsi.fscli.frontend.event.AbstractEvent;
import ch.supsi.fscli.frontend.event.OpenHelpEvent;
import ch.supsi.fscli.frontend.event.OpenPreferencesEvent;
import ch.supsi.fscli.frontend.model.AbstractModel;
import ch.supsi.fscli.frontend.model.FilesystemModel;
import ch.supsi.fscli.frontend.view.FeedbackView;
import ch.supsi.fscli.frontend.view.LogViewFxml;

public class FeedbackController {

    private static FeedbackController myself;

    private final AbstractModel model;

    private FeedbackController() {
        this.model = FilesystemModel.getInstance();
    }

    public static FeedbackController getInstance() {
        if (myself == null) {
            myself = new FeedbackController();
        }
        return myself;
    }

    public void fireOpenPreferencesEvent() {
        OpenPreferencesEvent event = new OpenPreferencesEvent(this, "log.openedPreferences", 0, 1);
        model.firePropertyChange(event);
    }

    public void fireOpenHelpEvent() {
        OpenHelpEvent event = new OpenHelpEvent(this, "log.openedHelp", 0, 1);
        model.firePropertyChange(event);
    }

}

