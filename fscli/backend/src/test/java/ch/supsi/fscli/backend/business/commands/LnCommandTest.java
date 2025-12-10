package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.translations.TranslationsController;
import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import ch.supsi.fscli.backend.business.filesystem.INode;
import ch.supsi.fscli.backend.business.filesystem.LinkNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class LnCommandTest {

    private FileSystem fs;
    private LnCommand command;
    private TranslationsController translations;

    @BeforeEach
    void setUp() throws Exception {
        Field instance = FileSystem.class.getDeclaredField("myself");
        instance.setAccessible(true);
        instance.set(null, null);

        fs = FileSystem.getInstance();
        translations = CommandTestHelper.createMockTranslationsController();
        command = new LnCommand(translations);
    }

    @Test
    void returnsUsageWhenArityIsWrong() {
        String result = command.execute(fs);
        assertTrue(result.startsWith("usage:"));

        command.setArgs(new String[] {"only-one"});
        result = command.execute(fs);
        assertTrue(result.startsWith("usage:"));

        command.setArgs(new String[] {"-s", "too-few"});
        result = command.execute(fs);
        assertTrue(result.startsWith("usage:"));
    }

    @Test
    void errorsWhenTargetMissing() {
        command.setArgs(new String[] {"missing", "link"});
        String result = command.execute(fs);

        assertTrue(result.startsWith("ln:"), "Error should start with ln:");
        assertTrue(result.contains("missing"));
    }

    @Test
    void preventsHardLinkToDirectory() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createDirectory(root, "dir");

        command.setArgs(new String[] {"dir", "dir-link"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty());
        assertTrue(result.contains("hard link"));
        assertNull(root.getChildId("dir-link"));
    }

    @Test
    void preventsOverwritingExistingEntry() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createFile(root, "target.txt");
        fs.createFile(root, "exists");

        command.setArgs(new String[] {"target.txt", "exists"});
        String result = command.execute(fs);

        assertFalse(result.isEmpty());
        assertTrue(result.contains("File exists"));
    }

    @Test
    void createsHardLinkAndIncrementsLinkCount() {
        DirectoryNode root = fs.getCurrentDirectory();
        FileNode file = fs.createFile(root, "file.txt");
        int originalLinks = file.getLinkCount();

        command.setArgs(new String[] {"file.txt", "file-hard"});
        String result = command.execute(fs);

        assertEquals("", result);
        assertEquals(file.getId(), root.getChildId("file-hard"));
        assertEquals(originalLinks + 1, file.getLinkCount());
    }

    @Test
    void createsSymbolicLink() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createFile(root, "file.txt");

        command.setArgs(new String[] {"-s", "file.txt", "sym"});
        String result = command.execute(fs);

        assertEquals("", result);
        Integer symId = root.getChildId("sym");
        assertNotNull(symId);
        INode node = fs.getInode(symId);
        assertTrue(node instanceof LinkNode);
        assertEquals("file.txt", ((LinkNode) node).getTargetPath());
    }
}
