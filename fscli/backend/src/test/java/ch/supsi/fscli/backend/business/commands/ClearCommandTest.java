package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClearCommandTest {

    private FileSystem fs;
    private ClearCommand command;

    @BeforeEach
    void setUp() throws Exception {
        Field instance = FileSystem.class.getDeclaredField("myself");
        instance.setAccessible(true);
        instance.set(null, null);

        fs = FileSystem.getInstance();
        command = new ClearCommand();
    }

    @Test
    void returnsClearTokenWhenNoArgs() {
        assertEquals(ICommand.CLEAR_OUTPUT_TOKEN, command.execute(fs));
    }

    @Test
    void returnsUsageWhenArgsProvided() {
        command.setArgs(new String[] {"extra"});
        assertEquals("usage: clear - clear the output area", command.execute(fs));
    }
}
