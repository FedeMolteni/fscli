package ch.supsi.fscli.backend.application.commands;

import ch.supsi.fscli.backend.TestInjector;
import ch.supsi.fscli.backend.application.translations.TranslationsController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommandControllerTest {

    private CommandController controller;
    private TranslationsController translationsController;

    @BeforeEach
    void setUp() {
        // Reset injector per avere istanze fresche per ogni test
        TestInjector.reset();

        // Ottieni istanze tramite Guice
        controller = TestInjector.getInstance(CommandController.class);
        translationsController = TestInjector.getInstance(TranslationsController.class);
    }

    @Test
    void returnsNullOnEmptyInput() {
        assertNull(controller.processCommand(null));
        assertNull(controller.processCommand(""));
    }

    @Test
    void returnsTranslatedErrorForUnknownCommand() {
        String expected = translationsController
                .translate("command.error.notFound")
                .replace("%s", "unknown");

        String output = controller.processCommand("unknown");

        assertEquals(expected, output);
    }

    @Test
    void executesKnownCommand() {
        String expected = translationsController
                .translate("command.hello.message");

        String output = controller.processCommand("hello");

        assertEquals(expected, output);
    }
}
