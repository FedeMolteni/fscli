package ch.supsi.fscli.backend.business;

import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileSystem;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FileSystemTest {

    @Test
    void testSingletonInitialization() {
        FileSystem fs = FileSystem.getInstance();

        assertNotNull(fs);
        assertNotNull(fs.getRoot());

        // Check that the root directory is correctly initialized
        assertEquals("/", fs.getRoot().getName());
        assertTrue(fs.getRoot().isDirectory());

        // At startup, the current directory should be the root
        assertEquals(fs.getRoot(), fs.getCurrentDirectory());
    }

    @Test
    void testSetCurrentDirectory() {
        FileSystem fs = FileSystem.getInstance();
        DirectoryNode original = fs.getCurrentDirectory();
        DirectoryNode newDir = new DirectoryNode("testDir", 10);

        // Change the current directory to a new one
        fs.setCurrentDirectory(newDir);
        assertEquals(newDir, fs.getCurrentDirectory());

        // Cleanup (optional but recommended when working with a Singleton):
        // restore the original state to avoid affecting other tests
        fs.setCurrentDirectory(original);
    }
}
