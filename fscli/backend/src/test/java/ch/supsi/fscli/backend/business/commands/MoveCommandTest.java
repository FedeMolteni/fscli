package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import ch.supsi.fscli.backend.business.filesystem.INode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class MoveCommandTest {

    private FileSystem fs;
    private MoveCommand command;

    @BeforeEach
    void setUp() throws Exception {
        Field instance = FileSystem.class.getDeclaredField("myself");
        instance.setAccessible(true);
        instance.set(null, null);

        fs = FileSystem.getInstance();
        command = new MoveCommand();
    }

    @Test
    void returnsUsageWhenWrongArity() {
        assertEquals("usage: mv <source> <destination> - move a file/directory to a new file/directory", command.execute(fs));

        command.setArgs(new String[] {"one"});
        assertEquals("usage: mv <source> <destination> - move a file/directory to a new file/directory", command.execute(fs));
    }

    @Test
    void errorsWhenSourceMissing() {
        command.setArgs(new String[] {"missing", "dest"});
        assertEquals("mv: cannot stat 'missing': No such file or directory", command.execute(fs));
    }

    @Test
    void renamesFileInSameDirectory() {
        DirectoryNode root = fs.getCurrentDirectory();
        FileNode file = fs.createFile(root, "old.txt");

        command.setArgs(new String[] {"old.txt", "new.txt"});
        String result = command.execute(fs);

        assertEquals("", result);
        assertNull(root.getChildId("old.txt"));
        Integer newId = root.getChildId("new.txt");
        assertNotNull(newId);
        assertEquals(file.getId(), newId);
    }

    @Test
    void movesIntoExistingDirectory() {
        DirectoryNode root = fs.getCurrentDirectory();
        FileNode file = fs.createFile(root, "file.txt");
        DirectoryNode destDir = fs.createDirectory(root, "target");

        command.setArgs(new String[] {"file.txt", "target"});
        String result = command.execute(fs);

        assertEquals("", result);
        assertNull(root.getChildId("file.txt"));
        assertEquals(file.getId(), destDir.getChildId("file.txt"));
    }

    @Test
    void preventsOverwritingExistingEntry() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createFile(root, "a.txt");
        fs.createFile(root, "b.txt");

        command.setArgs(new String[] {"a.txt", "b.txt"});
        String result = command.execute(fs);

        assertEquals("mv: cannot move 'a.txt' to 'b.txt': File exists", result);
        assertNotNull(root.getChildId("a.txt"));
        assertNotNull(root.getChildId("b.txt"));
    }

    @Test
    void preventsMovingDirectoryIntoItsSubdirectory() {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode parent = fs.createDirectory(root, "parent");
        DirectoryNode child = fs.createDirectory(parent, "child");

        command.setArgs(new String[] {"parent", "parent/child"});
        String result = command.execute(fs);

        assertEquals("mv: cannot move 'parent' to a subdirectory of itself", result);
        assertEquals(parent.getId(), root.getChildId("parent"));
        assertEquals(child.getId(), parent.getChildId("child"));
    }

    @Test
    void movingToSamePathIsNoOp() {
        DirectoryNode root = fs.getCurrentDirectory();
        FileNode file = fs.createFile(root, "file.txt");

        command.setArgs(new String[] {"file.txt", "file.txt"});
        String result = command.execute(fs);

        assertEquals("", result);
        assertEquals(file.getId(), root.getChildId("file.txt"));
    }
}
