package ch.supsi.fscli.backend.business;

import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import ch.supsi.fscli.backend.business.filesystem.FileNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DirectoryNodeTest {
    private DirectoryNode root;

    @BeforeEach
    void setup() {
        // Initialize a clean directory before each test
        root = new DirectoryNode("root", 0);
    }

    @Test
    void testAddChildSuccess() {
        FileNode file = new FileNode("file1.txt", 1);
        root.addChild(file);

        assertTrue(root.contains("file1.txt"));
        assertEquals(file, root.getChild("file1.txt"));
        // Verify that the parent reference was correctly set on the child
        assertEquals(root, file.getParent());
    }

    @Test
    void testAddChildDuplicateThrowsException() {
        String fileName = "test";
        FileNode file1 = new FileNode(fileName, 1);
        FileNode file2 = new FileNode(fileName, 2);

        root.addChild(file1);

        // Should throw an IllegalArgumentException if a child with the same name already exists
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            root.addChild(file2);
        });

        assertEquals("Name already exists in directory: " + fileName, exception.getMessage());
    }

    @Test
    void testRemoveChild() {
        FileNode file = new FileNode("toRemove", 1);
        root.addChild(file);

        boolean result = root.removeChild("toRemove");

        assertTrue(result);
        assertFalse(root.contains("toRemove"));
    }

    @Test
    void testRenameChild() {
        FileNode file = new FileNode("oldName", 1);
        root.addChild(file);

        // Rename a child node from oldName to newName
        root.renameChild("oldName", "newName");

        assertFalse(root.contains("oldName"));
        assertTrue(root.contains("newName"));
        // Ensure the node itself updated its internal name
        assertEquals("newName", file.getName());
    }
}
