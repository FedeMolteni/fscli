package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class ChangeDirectoryCommandTest {

    private FileSystem fs;
    private ChangeDirectoryCommand command;

    @BeforeEach
    void setUp() throws Exception {
        // Reset the FileSystem singleton to isolate test state
        Field instance = FileSystem.class.getDeclaredField("myself");
        instance.setAccessible(true);
        instance.set(null, null);

        fs = FileSystem.getInstance();
        command = new ChangeDirectoryCommand();
    }

    @Test
    void returnsErrorWhenNoArgumentsProvided() {
        assertEquals("usage: cd <path> - change the current directory", command.execute(fs));

        command.setArgs(new String[] {});
        assertEquals("usage: cd <path> - change the current directory", command.execute(fs));
    }

    @Test
    void returnsErrorWhenTooManyArgumentsProvided() {
        command.setArgs(new String[] {"one", "two"});
        assertEquals("usage: cd <path> - change the current directory", command.execute(fs));
    }

    @Test
    void failsWhenPathDoesNotExist() {
        command.setArgs(new String[] {"missing"});
        String result = command.execute(fs);

        assertEquals("cd: missing: No such file or directory", result);
        assertEquals(fs.getRootDirectory().getId(), fs.getCurrentDirectory().getId());
    }

    @Test
    void failsWhenTargetIsNotDirectory() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createFile(root, "file.txt");

        command.setArgs(new String[] {"file.txt"});
        String result = command.execute(fs);

        assertEquals("cd: file.txt: Not a directory", result);
        assertEquals(root.getId(), fs.getCurrentDirectory().getId());
    }

    @Test
    void changesToExistingRelativeDirectory() {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode dir = fs.createDirectory(root, "docs");

        command.setArgs(new String[] {"docs"});
        String result = command.execute(fs);

        assertEquals("", result);
        assertEquals(dir.getId(), fs.getCurrentDirectory().getId());
    }

    @Test
    void changesToAbsolutePath() {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode parent = fs.createDirectory(root, "parent");
        DirectoryNode child = fs.createDirectory(parent, "child");

        command.setArgs(new String[] {"/parent/child"});
        String result = command.execute(fs);

        assertEquals("", result);
        assertEquals(child.getId(), fs.getCurrentDirectory().getId());
    }

    @Test
    void supportsDotAndDotDotResolution() {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode parent = fs.createDirectory(root, "parent");
        DirectoryNode child = fs.createDirectory(parent, "child");

        // Move to parent/child from root
        command.setArgs(new String[] {"parent/child"});
        assertEquals("", command.execute(fs));
        assertEquals(child.getId(), fs.getCurrentDirectory().getId());

        // cd . should stay in the same place
        command.setArgs(new String[] {"."});
        assertEquals("", command.execute(fs));
        assertEquals(child.getId(), fs.getCurrentDirectory().getId());

        // cd .. should move to parent
        command.setArgs(new String[] {".."});
        assertEquals("", command.execute(fs));
        assertEquals(parent.getId(), fs.getCurrentDirectory().getId());
    }
}
