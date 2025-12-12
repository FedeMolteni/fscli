package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.controller.*;
import ch.supsi.fscli.frontend.model.AbstractModel;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextBoundsType;

@Singleton
public class CommandLineViewFxml implements ControlledFxView {

    private FileSystemController fileSystemController;
    private final PreferencesController preferencesController;
    private final FontController fontController;
    private final Parent root;

    @FXML
    private HBox commandLinePane;

    @FXML
    private Label commandLineLabel;

    @FXML
    private TextField commandLine;

    @FXML
    private Button enter;

    @Inject
    public CommandLineViewFxml(FxmlViewLoader fxmlViewLoader, PreferencesController preferencesController, FontController fontController) {
        this.fontController = fontController;
        this.preferencesController = preferencesController;
        this.root = fxmlViewLoader.load(this, "/commandline.fxml");
    }

    @Override
    public void initialize(EventHandler eventHandler, AbstractModel model) {
        fileSystemController = (FileSystemController) eventHandler;

        fontController.applyFont(root, "commandline");

        createBehaviour();
        // Disabilita i componenti di input all'avvio
        disableInputComponents();
    }

    private void createBehaviour() {
        // enter button
        enter.setOnAction(event ->  {
            fileSystemController.processCommand(commandLine.getText());
            // OutputViewFxml si aggiorna automaticamente tramite Observer pattern
            update();
        });

        // enter character sent with cursor in text field
        commandLine.setOnAction(event -> {
            fileSystemController.processCommand(commandLine.getText());
            // OutputViewFxml si aggiorna automaticamente tramite Observer pattern
            update();
        });

        try {
            Object columnPref = preferencesController.getPreference("commandline.columns");
            int columns = 50; // Fallback value (matches the original FXML)
            if (columnPref != null) {
                columns = Integer.parseInt(columnPref.toString());
            }
            // Used to adapt the initial width of the window as in the Non-functional requirements
            commandLine.setPrefColumnCount(columns);
            HBox.setHgrow(commandLine, Priority.NEVER);
            updateWidthBasedOnFont(columns);
        } catch (NumberFormatException e) {
            System.err.println("Valore non valido per commandline.columns, uso il default. Errore: " + e.getMessage());
            commandLine.setPrefColumnCount(50); // Fallback
        }
    }

    /**
     * Measures the width required to display 'columns' characters
     * based on the current font of the TextField, using a Text node for measurement.
     */
    private void updateWidthBasedOnFont(int columns) {
        Font font = commandLine.getFont();
        if (font == null) {
            // Fallback: set prefColumnCount and return
            commandLine.setPrefColumnCount(columns);
            return;
        }

        // Build a sample string. For proportional fonts, use a mixed set of characters
        String sample = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        // Generate a string of the desired length for a more accurate measurement
        String sampleForN = buildSampleForColumns(sample, columns);

        Text textMeasure = new Text(sampleForN);
        textMeasure.setFont(font);
        // Use VISUAL bounds type to include graphical aspects of glyphs
        textMeasure.setBoundsType(TextBoundsType.VISUAL);

        // If the TextField's scene is available, we can reuse applyCss from the current scene
        if (commandLine.getScene() != null) {
            // Apply CSS to get accurate measurements relative to the font/fallback
            textMeasure.applyCss();
        } else {
            // Create a temporary scene to allow Text to correctly compute its layout
            new Scene(new Group(textMeasure));
            textMeasure.applyCss();
        }

        double totalWidth = getTotalWidth(textMeasure);

        // Set widths to lock the TextField inside the HBox
        commandLine.setPrefWidth(totalWidth);
        commandLine.setMinWidth(totalWidth);
        commandLine.setMaxWidth(totalWidth);
    }

    private double getTotalWidth(Text textMeasure) {
        double textWidth = textMeasure.getLayoutBounds().getWidth();

        // Get the real internal padding if available
        double padding = 0;
        Insets insets = commandLine.getInsets();
        if (insets != null) {
            padding = insets.getLeft() + insets.getRight();
        } else {
            // Empirical fallback (depends on your CSS)
            padding = 10;
        }

        // Consider the caret and border, a small empirical value
        double extra = 6; // Adjust based on your theme

        return textWidth + padding + extra;
    }

    // Builds a string of length 'columns' by repeating the 'sample' string
    private String buildSampleForColumns(String sample, int columns) {
        if (columns <= 0) return "";
        StringBuilder sb = new StringBuilder(columns);
        while (sb.length() < columns) {
            int remain = columns - sb.length();
            if (remain >= sample.length()) {
                sb.append(sample);
            } else {
                sb.append(sample, 0, remain);
            }
        }
        return sb.toString();
    }

    @Override
    public Node getNode() {
        return commandLinePane;
    }

    @Override
    public void update() {
        // delete current command
        commandLine.setText("");

        // we may add this to keep the cursor in the command line after a command has been sent
        // commandLine.requestFocus();
        System.out.println(this.getClass().getSimpleName() + " updated..." + System.currentTimeMillis());
    }

    /**
     * Disabilita i componenti di input (TextField e Button).
     * Chiamato all'avvio quando non c'è ancora un filesystem attivo.
     */
    public void disableInputComponents() {
        commandLine.setDisable(true);
        enter.setDisable(true);
    }

    /**
     * Abilita i componenti di input (TextField e Button).
     * Chiamato quando viene creato un nuovo filesystem o aperto uno esistente.
     */
    public void enableInputComponents() {
        commandLine.setDisable(false);
        enter.setDisable(false);
    }

}