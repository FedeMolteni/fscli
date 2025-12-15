package ch.supsi.fscli.backend.integration;

import ch.supsi.fscli.backend.TestInjector;
import ch.supsi.fscli.backend.application.preferences.PreferencesController;
import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.commands.*;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di integrazione che verifica il funzionamento dei comandi con traduzioni reali.
 * Questi test usano il sistema di traduzioni reale (non mock) per verificare che
 * i messaggi siano correttamente tradotti in tutte le lingue supportate.
 */
class CommandsWithTranslationsIntegrationTest {

    private FileSystem fs;
    private PreferencesController preferencesController;
    private TranslationsController translationsController;

    @BeforeEach
    void setUp() {
        TestInjector.reset();
        fs = TestInjector.getInstance(FileSystem.class);
        preferencesController = TestInjector.getInstance(PreferencesController.class);
        translationsController = TestInjector.getInstance(TranslationsController.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"en-US", "it-CH"})
    void changeDirectoryCommandUsesTranslations(String languageTag) {
        // Imposta la lingua
        setLanguage(languageTag);

        // Crea il comando usando l'injector
        ChangeDirectoryCommand command = TestInjector.getInstance(ChangeDirectoryCommand.class);

        // Test: errore quando directory non esiste
        command.setArgs(new String[] {"nonexistent"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error message");
        assertTrue(result.startsWith("cd:"), "Error should start with cd:");
        assertTrue(result.contains("nonexistent"), "Error should mention the path");

        // Test: synopsis è tradotto
        String synopsis = command.getSynopsis();
        assertFalse(synopsis.isEmpty(), "Synopsis should not be empty");
        assertTrue(synopsis.contains("cd"), "Synopsis should mention cd");

        // Verifica che il testo sia nella lingua corretta
        if ("it-CH".equals(languageTag)) {
            assertTrue(synopsis.contains("directory") || synopsis.contains("percorso"),
                      "Italian synopsis should contain Italian words");
        } else {
            assertTrue(synopsis.contains("directory") || synopsis.contains("path"),
                      "English synopsis should contain English words");
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"en-US", "it-CH"})
    void moveCommandUsesTranslations(String languageTag) {
        setLanguage(languageTag);

        MoveCommand command = TestInjector.getInstance(MoveCommand.class);

        // Test: errore quando source non esiste
        command.setArgs(new String[] {"missing", "dest"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error message");
        assertTrue(result.startsWith("mv:"), "Error should start with mv:");
        assertTrue(result.contains("missing"), "Error should mention missing file");

        // Test: synopsis è tradotto
        String synopsis = command.getSynopsis();
        assertFalse(synopsis.isEmpty(), "Synopsis should not be empty");
        assertTrue(synopsis.contains("mv"), "Synopsis should mention mv");
    }

    @ParameterizedTest
    @ValueSource(strings = {"en-US", "it-CH"})
    void helpCommandUsesTranslations(String languageTag) {
        setLanguage(languageTag);

        HelpCommand command = TestInjector.getInstance(HelpCommand.class);

        // Test: lista comandi
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return list of commands");
        assertTrue(result.contains("help"), "Should list help command");
        assertTrue(result.contains("clear"), "Should list clear command");
        assertTrue(result.contains("mv"), "Should list mv command");

        // Ogni comando dovrebbe avere una synopsis tradotta
        String[] lines = result.split("\n");
        assertTrue(lines.length > 0, "Should have multiple command lines");

        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                assertTrue(line.contains(" - "),
                          "Each line should have format 'command - description'");
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"en-US", "it-CH"})
    void clearCommandUsesTranslations(String languageTag) {
        setLanguage(languageTag);

        ClearCommand command = TestInjector.getInstance(ClearCommand.class);

        // Test: con argomenti ritorna usage
        command.setArgs(new String[] {"extra"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return usage");
        assertTrue(result.contains("clear"), "Usage should mention clear");

        // Verifica il prefisso "usage:" nella lingua corretta
        if ("it-CH".equals(languageTag)) {
            assertTrue(result.startsWith("uso:"), "Italian should start with 'uso:'");
        } else {
            assertTrue(result.startsWith("usage:"), "English should start with 'usage:'");
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"en-US", "it-CH"})
    void touchCommandUsesTranslations(String languageTag) {
        setLanguage(languageTag);

        TouchCommand command = TestInjector.getInstance(TouchCommand.class);

        // Test: errore quando parent directory manca
        command.setArgs(new String[] {"missing/file.txt"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error message");
        assertTrue(result.contains("touch:"), "Error should start with touch:");
        assertTrue(result.contains("missing/file.txt"), "Error should mention the path");
    }

    @ParameterizedTest
    @ValueSource(strings = {"en-US", "it-CH"})
    void makeDirectoryCommandUsesTranslations(String languageTag) {
        setLanguage(languageTag);

        MakeDirectoryCommand command = TestInjector.getInstance(MakeDirectoryCommand.class);

        // Test: errore quando parent directory manca
        command.setArgs(new String[] {"missing/dir"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty(), "Should return error message");
        assertTrue(result.contains("mkdir:"), "Error should start with mkdir:");
        assertTrue(result.contains("missing/dir"), "Error should mention the path");
    }

    /**
     * Helper per impostare la lingua corrente
     */
    private void setLanguage(String languageTag) {
        preferencesController.setPreference("language-tag", languageTag);

        // Reset TestInjector per ricaricare le traduzioni
        TestInjector.reset();
        fs = TestInjector.getInstance(FileSystem.class);
        preferencesController = TestInjector.getInstance(PreferencesController.class);
        translationsController = TestInjector.getInstance(TranslationsController.class);
    }
}
