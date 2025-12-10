package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.controller.FontController;
import ch.supsi.fscli.frontend.controller.PreferencesController;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FontControllerTest {

    @Mock
    private PreferencesController preferencesController;

    private FontController fontController;

    @BeforeEach
    void setUp() {
        // Create FontController instance with mocked PreferencesController
        fontController = new FontController(preferencesController);
    }

    @Test
    void applyFont() {
        // Test the applyFont(Node, String, double) method

        // Test with null node
        fontController.applyFont(null, "TestFont", 12.0);
        // No exception expected, just returns

        // Test with valid node and no existing style
        Node node1 = new Pane();
        fontController.applyFont(node1, "TestFont", 12.5);
        String expected1 = "-fx-font-family: 'TestFont'; -fx-font-size: 12.5;";
        assertEquals(expected1, node1.getStyle());

        // Test with valid node and existing style
        Node node2 = new Pane();
        node2.setStyle("-fx-background-color: red;");
        fontController.applyFont(node2, "AnotherFont", 10.0);
        String expected2 = "-fx-font-family: 'AnotherFont'; -fx-font-size: 10.0;-fx-background-color: red;";
        assertEquals(expected2, node2.getStyle());

        // Test with integer font size (should format as .0)
        Node node3 = new Pane();
        fontController.applyFont(node3, "IntegerFont", 14.0);
        String expected3 = "-fx-font-family: 'IntegerFont'; -fx-font-size: 14.0;";
        assertEquals(expected3, node3.getStyle());
    }

    @Test
    void testApplyFont() {
        // Test the applyFont(Node, String viewName) method
        // Mock PreferencesController to return null preferences (fallback to defaults)
        when(preferencesController.getPreference("testView.font-family")).thenReturn(null);
        when(preferencesController.getPreference("testView.font-size")).thenReturn(null);

        // Test with null node
        fontController.applyFont(null, "testView");
        // No exception expected, just returns

        // Test with valid node and default preferences
        Node node = new Pane();
        fontController.applyFont(node, "testView");
        String expected = "-fx-font-family: 'Arial'; -fx-font-size: 14.0;";
        assertEquals(expected, node.getStyle());

        // Verify that PreferencesController was called twice (once with null, once with valid node)
        verify(preferencesController, times(2)).getPreference("testView.font-family");
        verify(preferencesController, times(2)).getPreference("testView.font-size");
    }

    @Test
    void testApplyFontWithCustomPreferences() {
        // Test with custom font preferences from PreferencesController
        when(preferencesController.getPreference("customView.font-family")).thenReturn("Courier");
        when(preferencesController.getPreference("customView.font-size")).thenReturn("16.0");

        Node node = new Pane();
        fontController.applyFont(node, "customView");
        String expected = "-fx-font-family: 'Courier'; -fx-font-size: 16.0;";
        assertEquals(expected, node.getStyle());

        // Verify preferences were retrieved
        verify(preferencesController).getPreference("customView.font-family");
        verify(preferencesController).getPreference("customView.font-size");
    }
}