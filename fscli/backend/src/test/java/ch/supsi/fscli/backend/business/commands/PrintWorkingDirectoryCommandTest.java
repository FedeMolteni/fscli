package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PrintWorkingDirectoryCommandTest {

    private FileSystem fs;
    private PrintWorkingDirectoryCommand command;

    @BeforeEach
    void setUp() throws Exception {
        // Reset singleton to ensure isolated filesystem per test
        Field instance = FileSystem.class.getDeclaredField("myself");
        instance.setAccessible(true);
        instance.set(null, null);

        fs = FileSystem.getInstance();
        command = new PrintWorkingDirectoryCommand();
    }

    @Test
    void returnsRootWhenAtRoot() {
        assertEquals("/", command.execute(fs));
    }

    @Test
    void returnsAbsolutePathForNestedDirectory() throws Exception {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode parent = fs.createDirectory(root, "parent");
        DirectoryNode child = fs.createDirectory(parent, "child");

        setCurrentDirectory(child.getId());

        String result = command.execute(fs);

        assertEquals("/parent/child", result);
    }

    @Test
    void handlesMissingParentGracefully() throws Exception {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode orphan = fs.createDirectory(root, "orphan");

        // Break the ".." link to simulate corrupted structure
        orphan.removeChild("..");
        setCurrentDirectory(orphan.getId());

        String result = command.execute(fs);

        // Fallback is a safe root to avoid null dereference
        assertEquals("/", result);
    }

    private void setCurrentDirectory(int id) throws Exception {
        Field currentDirField = FileSystem.class.getDeclaredField("currentDirectoryId");
        currentDirField.setAccessible(true);
        currentDirField.set(fs, id);

        assertNotNull(fs.getInode(id));
    }
}
