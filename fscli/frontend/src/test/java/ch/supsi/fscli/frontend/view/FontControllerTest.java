package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.controller.FontController;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FontControllerTest {

    @Test
    void applyFont() {
        // Test the applyFont(Node, String, double) method

        // Test with null node
        FontController.applyFont(null, "TestFont", 12.0);
        // No exception expected, just returns

        // Test with valid node and no existing style
        Node node1 = new Pane();
        FontController.applyFont(node1, "TestFont", 12.5);
        String expected1 = "-fx-font-family: 'TestFont'; -fx-font-size: 12.5;";
        assertEquals(expected1, node1.getStyle());

        // Test with valid node and existing style
        Node node2 = new Pane();
        node2.setStyle("-fx-background-color: red;");
        FontController.applyFont(node2, "AnotherFont", 10.0);
        String expected2 = "-fx-font-family: 'AnotherFont'; -fx-font-size: 10.0;-fx-background-color: red;";
        assertEquals(expected2, node2.getStyle());

        // Test with integer font size (should format as .0)
        Node node3 = new Pane();
        FontController.applyFont(node3, "IntegerFont", 14.0);
        String expected3 = "-fx-font-family: 'IntegerFont'; -fx-font-size: 14.0;";
        assertEquals(expected3, node3.getStyle());
    }

    @Test
    void testApplyFont() {
        // Test the applyFont(Node, String viewName) method
        // Assuming no preferences are set, it should fallback to defaults

        // Test with null node
        FontController.applyFont(null, "testView");
        // No exception expected, just returns

        // Test with valid node and default preferences
        Node node = new Pane();
        FontController.applyFont(node, "testView");
        String expected = "-fx-font-family: 'Arial'; -fx-font-size: 14.0;";
        assertEquals(expected, node.getStyle());

        // Note: Thorough testing of preference loading would require mocking PreferencesController,
        // but since no mocking framework is imported, we test the default fallback behavior.
    }
}