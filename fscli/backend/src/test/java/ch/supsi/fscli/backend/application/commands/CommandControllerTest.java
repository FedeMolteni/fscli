package ch.supsi.fscli.backend.application.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class CommandControllerTest {

    @BeforeEach
    void resetSingletons() throws Exception {
        resetSingleton(FileSystem.class, "myself");
        resetSingleton(CommandController.class, "myself");
        resetSingleton(TranslationsController.class, "myself");
    }

    @Test
    void returnsNullOnEmptyInput() {
        CommandController controller = CommandController.getInstance();

        assertNull(controller.processCommand(null));
        assertNull(controller.processCommand(""));
    }

    @Test
    void returnsTranslatedErrorForUnknownCommand() {
        CommandController controller = CommandController.getInstance();
        String expected = TranslationsController.getInstance()
                .translate("command.error.notFound")
                .replace("%s", "unknown");

        String output = controller.processCommand("unknown");

        assertEquals(expected, output);
    }

    @Test
    void executesKnownCommand() {
        CommandController controller = CommandController.getInstance();
        String expected = TranslationsController.getInstance()
                .translate("command.hello.message");

        String output = controller.processCommand("hello");

        assertEquals(expected, output);
    }

    private void resetSingleton(Class<?> clazz, String fieldName) throws Exception {
        Field instance = clazz.getDeclaredField(fieldName);
        instance.setAccessible(true);
        instance.set(null, null);
    }
}
