package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class ClearCommandTest {

    private FileSystem fs;
    private ClearCommand command;
    private TranslationsController mockTranslations;

    @BeforeEach
    void setUp() throws Exception {
        // Reset FileSystem singleton
        Field instance = FileSystem.class.getDeclaredField("myself");
        instance.setAccessible(true);
        instance.set(null, null);

        fs = FileSystem.getInstance();

        // Crea il mock di TranslationsController
        mockTranslations = CommandTestHelper.createMockTranslationsController();

        // Usa dependency injection
        command = new ClearCommand(mockTranslations);
    }

    @Test
    void returnsClearTokenWhenNoArgs() {
        assertEquals(ICommand.CLEAR_OUTPUT_TOKEN, command.execute(fs));
    }

    @Test
    void returnsUsageWhenArgsProvided() {
        command.setArgs(new String[] {"extra"});
        String result = command.execute(fs);

        assertTrue(result.startsWith("usage:"), "Should return usage when args provided");
        assertTrue(result.contains("clear"), "Usage should mention clear command");
    }
}
