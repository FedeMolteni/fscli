package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.backend.application.PreferencesController;
import ch.supsi.fscli.frontend.controller.EventHandler;
import ch.supsi.fscli.frontend.controller.FxmlViewLoader;
import ch.supsi.fscli.frontend.model.AbstractModel;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;

public class CommandLineViewFxml implements ControlledFxView {

    private static CommandLineViewFxml myself;
    private AbstractModel filesystemModel;
    //private final FileSystemController fileSystemController;

    private static final PreferencesController preferencesController = PreferencesController.getInstance();

    @FXML
    private HBox commandLinePane;

    @FXML
    private Label commandLineLabel;

    @FXML
    private TextField commandLine;

    @FXML
    private Button enter;

    private CommandLineViewFxml() {}

    public static CommandLineViewFxml getInstance() {
        if (myself == null) {
            myself = new CommandLineViewFxml();
            FxmlViewLoader.getInstance().load(myself, "/commandline.fxml");
        }

        return myself;
    }

    @Override
    public void initialize(EventHandler eventHandler, AbstractModel model) {
        //fileSystemController = (FileSystemController) eventHandler;
        filesystemModel = model;
        createBehaviour();
    }

    private void createBehaviour() {
        // enter button
        //enter.setOnAction(event ->  fileSystemController.processCommand());

        // enter character sent with cursor in text field
        //commandLine.setOnAction(event ->  fileSystemController.processCommand());

        try {
            Object columnPref = preferencesController.getPreference("commandline.columns");
            int columns = 50; // Fallback value (matches the original FXML)
            if (columnPref != null) {
                columns = Integer.parseInt(columnPref.toString());
            }
            // Used to adapt the initial width of the window as in the Non-functional requirements
            commandLine.setPrefColumnCount(columns);

            // Set an effective limit on the number of characters that can be typed
            final int maxChars = columns;
            commandLine.setTextFormatter(new TextFormatter<String>(change ->
                    change.getControlNewText().length() <= maxChars ? change : null
            ));
        } catch (NumberFormatException e) {
            System.err.println("Valore non valido per commandline.columns, uso il default. Errore: " + e.getMessage());
            commandLine.setPrefColumnCount(50); // Fallback
        }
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

}