package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.TestInjector;
import ch.supsi.fscli.backend.application.commands.CommandBusinessInterface;
import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class HelpCommandTest {

    private FileSystem fs;
    private HelpCommand command;
    private TranslationsController mockTranslations;
    private CommandBusinessInterface commandModel;

    @BeforeEach
    void setUp() {
        TestInjector.reset();
        fs = TestInjector.getInstance(FileSystem.class);
        mockTranslations = CommandTestHelper.createMockTranslationsController();
        commandModel = TestInjector.getInstance(CommandBusinessInterface.class);
        command = new HelpCommand(mockTranslations, commandModel);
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
