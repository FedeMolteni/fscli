package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class TouchCommandTest {

    private FileSystem fs;
    private TouchCommand command;

    @BeforeEach
    void setUp() throws Exception {
        Field instance = FileSystem.class.getDeclaredField("myself");
        instance.setAccessible(true);
        instance.set(null, null);

        fs = FileSystem.getInstance();
        command = new TouchCommand();
    }

    @Test
    void returnsErrorWhenNoArgumentsProvided() {
        assertEquals("usage: touch <file>... - create empty files", command.execute(fs));

        command.setArgs(new String[] {});
        assertEquals("usage: touch <file>... - create empty files", command.execute(fs));
    }

    @Test
    void createsEmptyFileInCurrentDirectory() {
        command.setArgs(new String[] {"file.txt"});
        String result = command.execute(fs);

        assertEquals("", result);

        DirectoryNode root = fs.getCurrentDirectory();
        Integer fileId = root.getChildId("file.txt");
        assertNotNull(fileId);

        FileNode file = (FileNode) fs.getInode(fileId);
        assertNotNull(file);
        assertEquals(1, file.getLinkCount());
    }

    @Test
    void reportsErrorWhenParentDirectoryMissing() {
        command.setArgs(new String[] {"missing/file.txt"});
        String result = command.execute(fs);

        assertEquals("touch: cannot touch ‘missing/file.txt’: No such file or directory\n", result);
        assertNull(fs.getCurrentDirectory().getChildId("missing"));
    }

    @Test
    void noOpIfFileAlreadyExists() {
        DirectoryNode root = fs.getCurrentDirectory();
        FileNode file = fs.createFile(root, "file.txt");
        assertEquals(1, file.getLinkCount());

        command.setArgs(new String[] {"file.txt"});
        String result = command.execute(fs);

        assertEquals("", result);
        assertEquals(1, file.getLinkCount(), "touch should not create new inode when file exists");
        assertSame(file, fs.getInode(file.getId()));
    }

    @Test
    void processesMultipleArgumentsAndAggregatesErrors() {
        DirectoryNode root = fs.getCurrentDirectory();
        fs.createDirectory(root, "docs");

        command.setArgs(new String[] {"docs/readme.md", "missing/file.txt"});
        String result = command.execute(fs);

        assertEquals("touch: cannot touch ‘missing/file.txt’: No such file or directory\n", result);
        assertNotNull(((DirectoryNode) fs.resolvePath("/docs")).getChildId("readme.md"));
        assertNull(root.getChildId("missing"));
    }
}
