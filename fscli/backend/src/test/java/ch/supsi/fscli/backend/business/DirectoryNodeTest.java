package ch.supsi.fscli.backend.business;

import ch.supsi.fscli.backend.business.filesystem.DirectoryNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DirectoryNodeTest {

    private DirectoryNode dir;

    @BeforeEach
    void setup() {
        // Creiamo una directory con ID arbitrario 0
        dir = new DirectoryNode(0);
    }

    @Test
    void testInitialization() {
        // Una directory appena creata deve contenere "."
        assertNotNull(dir.getChildren());
        assertTrue(dir.getChildren().containsKey("."));
        assertEquals(0, dir.getChildId("."));
    }

    @Test
    void testAddChild() {
        // Simuliamo l'aggiunta di un file con ID 5
        dir.addChild("testFile.txt", 5);

        assertTrue(dir.getChildren().containsKey("testFile.txt"));
        assertEquals(5, dir.getChildId("testFile.txt"));
    }

    @Test
    void testRemoveChild() {
        dir.addChild("toRemove", 10);
        assertTrue(dir.getChildren().containsKey("toRemove"));

        dir.removeChild("toRemove");

        assertFalse(dir.getChildren().containsKey("toRemove"));
        assertNull(dir.getChildId("toRemove"));
    }

    @Test
    void testGetChildIdReturnsNullForNonExistent() {
        assertNull(dir.getChildId("nonEsiste"));
    }

    @Test
    void testOverwriteChild() {
        // Se aggiungo due volte la stessa chiave, la mappa si aggiorna
        // (Nota: la logica per impedire duplicati sta nel comando Mkdir/Touch,
        // DirectoryNode è solo un contenitore stupido)
        dir.addChild("file", 1);
        dir.addChild("file", 2);

        assertEquals(2, dir.getChildId("file"));
    }
}