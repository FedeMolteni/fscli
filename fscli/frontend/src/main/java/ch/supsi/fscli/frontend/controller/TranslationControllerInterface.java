package ch.supsi.fscli.frontend.controller;

import java.util.List;

/**
 * Interfaccia per il controller delle traduzioni.
 */
public interface TranslationControllerInterface {
    String translate(String key);
    List<String> getSupportedLanguageTags();
}
