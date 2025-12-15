package ch.supsi.fscli.frontend.model;

import java.util.List;

/**
 * Interfaccia per il modello delle traduzioni.
 */
public interface TranslationsModelInterface {
    String translate(String key);
    List<String> getSupportedLanguageTags();
}
