package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ListCommandTest {

    private FileSystem fs;
    private ListCommand command;

    @BeforeEach
    void setUp() throws Exception {
        Field instance = FileSystem.class.getDeclaredField("myself");
        instance.setAccessible(true);
        instance.set(null, null);

        fs = FileSystem.getInstance();
        command = new ListCommand();
    }

    @Test
    void listsDirectoriesWithTrailingSlash() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createDirectory(root, "docs");
        fs.createFile(root, "file.txt");

        String output = command.execute(fs);

        assertEquals("docs/ file.txt ", output);
    }

    @Test
    void errorsWhenPathMissing() {
        command.setArgs(new String[] {"missing"});

        String output = command.execute(fs);

        assertEquals("ls: cannot access 'missing': No such file or directory\n", output);
    }

    @Test
    void errorsWhenTargetIsFile() {
        DirectoryNode root = fs.getCurrentDirectory();
        FileNode file = fs.createFile(root, "file.txt");
        assertNotNull(file);

        command.setArgs(new String[] {"file.txt"});

        String output = command.execute(fs);

        assertEquals("ls: 'file.txt': Not a directory\n", output);
    }
}
