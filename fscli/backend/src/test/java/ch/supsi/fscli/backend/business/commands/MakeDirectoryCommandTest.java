package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class MakeDirectoryCommandTest {

    private FileSystem fs;
    private MakeDirectoryCommand command;

    @BeforeEach
    void setUp() throws Exception {
        // Reset the FileSystem singleton to keep tests isolated
        Field instance = FileSystem.class.getDeclaredField("myself");
        instance.setAccessible(true);
        instance.set(null, null);

        fs = FileSystem.getInstance();
        command = new MakeDirectoryCommand();
    }

    @Test
    void executeReturnsErrorWhenNoArgumentsProvided() {
        assertEquals("usage: mkdir <dir>... - create directories", command.execute(fs));

        command.setArgs(new String[] {});
        assertEquals("usage: mkdir <dir>... - create directories", command.execute(fs));
    }

    @Test
    void executeCreatesDirectoryInCurrentFolder() {
        command.setArgs(new String[] {"docs"});

        String result = command.execute(fs);

        assertEquals("", result);

        DirectoryNode root = fs.getCurrentDirectory();
        Integer docsId = root.getChildId("docs");
        assertNotNull(docsId);

        DirectoryNode docs = (DirectoryNode) fs.getInode(docsId);
        assertNotNull(docs);
        assertEquals(docsId, docs.getChildId("."));
        assertEquals(root.getId(), docs.getChildId(".."));
    }

    @Test
    void executeFailsWhenParentDirectoryIsMissing() {
        command.setArgs(new String[] {"missing/dir"});

        String result = command.execute(fs);

        assertEquals("mkdir: cannot create directory ‘missing/dir’: No such file or directory\n", result);
        assertNull(fs.getCurrentDirectory().getChildId("missing"));
    }

    @Test
    void executeReportsErrorWhenDirectoryAlreadyExists() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createDirectory(root, "docs");

        command.setArgs(new String[] {"docs"});
        String result = command.execute(fs);

        assertEquals("mkdir: cannot create directory ‘docs’: File exists\n", result);
        assertNotNull(root.getChildId("docs"));
    }

    @Test
    void executeProcessesMultipleArgumentsWithMixedResults() {
        DirectoryNode root = fs.getCurrentDirectory();
        DirectoryNode parent = fs.createDirectory(root, "parent");

        command.setArgs(new String[] {"parent/child", "missing/sub"});
        String result = command.execute(fs);

        assertEquals("mkdir: cannot create directory ‘missing/sub’: No such file or directory\n", result);
        assertNotNull(parent.getChildId("child"));
        assertNull(root.getChildId("missing"));
    }
}
