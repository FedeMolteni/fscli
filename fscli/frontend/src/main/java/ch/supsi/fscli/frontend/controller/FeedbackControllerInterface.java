package ch.supsi.fscli.frontend.controller;

/**
 * Interfaccia per il controller del feedback/log.
 */
public interface FeedbackControllerInterface {
    void appendLocalizedMessage(String key);
    void appendMessage(String message);
}
