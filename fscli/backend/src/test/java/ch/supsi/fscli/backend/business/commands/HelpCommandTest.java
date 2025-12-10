package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertTrue;

class HelpCommandTest {

    private FileSystem fs;
    private HelpCommand command;
    private TranslationsController mockTranslations;

    @BeforeEach
    void setUp() throws Exception {
        // Reset FileSystem singleton tramite reflection!
        Field instance = FileSystem.class.getDeclaredField("myself");
        instance.setAccessible(true);
        instance.set(null, null);

        fs = FileSystem.getInstance();

        // Crea il mock di TranslationsController
        mockTranslations = CommandTestHelper.createMockTranslationsController();

        // Usa dependency injection
        command = new HelpCommand(mockTranslations);
    }

    @Test
    void returnsUsageWhenArgsProvided() {
        command.setArgs(new String[] {"extra"});
        String result = command.execute(fs);

        assertTrue(result.startsWith("usage:"), "Should return usage when args provided");
        assertTrue(result.contains("help"), "Usage should mention help");
    }

    @Test
    void listsAvailableCommandsWithSynopsis() {
        String output = command.execute(fs);

        // Verifica che l'output contenga riferimenti ai comandi principali
        assertTrue(output.contains("help"), "Output should list help command");
        assertTrue(output.contains("clear"), "Output should list clear command");
        assertTrue(output.contains("mv"), "Output should list mv command");

        // Verifica che ogni riga contenga un trattino (formato: "command - description")
        String[] lines = output.split("\n");
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                assertTrue(line.contains(" - "),
                          "Each command line should have format 'command - description': " + line);
            }
        }
    }
}
