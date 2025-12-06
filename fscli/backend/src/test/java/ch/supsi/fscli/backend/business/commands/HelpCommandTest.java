package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class HelpCommandTest {

    private FileSystem fs;
    private HelpCommand command;

    @BeforeEach
    void setUp() throws Exception {
        Field instance = FileSystem.class.getDeclaredField("myself");
        instance.setAccessible(true);
        instance.set(null, null);

        fs = FileSystem.getInstance();
        command = new HelpCommand();
    }

    @Test
    void returnsUsageWhenArgsProvided() {
        command.setArgs(new String[] {"extra"});
        assertEquals("usage: help - show a list of the available commands, with their synopsis", command.execute(fs));
    }

    @Test
    void listsAvailableCommandsWithSynopsis() {
        String output = command.execute(fs);

        assertTrue(output.contains("help - show a list of the available commands, with their synopsis"));
        assertTrue(output.contains("clear - clear the output area"));
        assertTrue(output.contains("mv <source> <destination> - move a file/directory to a new file/directory"));
    }
}
