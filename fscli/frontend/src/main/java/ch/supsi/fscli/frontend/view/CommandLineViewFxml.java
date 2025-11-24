package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.backend.application.PreferencesController;
import ch.supsi.fscli.frontend.controller.EventHandler;
import ch.supsi.fscli.frontend.controller.FileSystemController;
import ch.supsi.fscli.frontend.controller.FxmlViewLoader;
import ch.supsi.fscli.frontend.controller.OutputController;
import ch.supsi.fscli.frontend.model.AbstractModel;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

public class CommandLineViewFxml implements ControlledFxView {

    private static CommandLineViewFxml myself;

    private AbstractModel filesystemModel;
    private FileSystemController fileSystemController;
    private final OutputController outputController;

    @FXML
    private HBox commandLinePane;

    @FXML
    private Label commandLineLabel;

    @FXML
    private TextField commandLine;

    @FXML
    private Button enter;

    private CommandLineViewFxml() {
        outputController = OutputController.getInstance();
    }

    public static CommandLineViewFxml getInstance() {
        if (myself == null) {
            myself = new CommandLineViewFxml();
            FxmlViewLoader.getInstance().load(myself, "/commandline.fxml");
        }

        return myself;
    }

    @Override
    public void initialize(EventHandler eventHandler, AbstractModel model) {
        fileSystemController = (FileSystemController) eventHandler;
        filesystemModel = model;
        createBehaviour();
    }

    private void createBehaviour() {
        // enter button
        enter.setOnAction(event ->  {
            String out = fileSystemController.processCommand(commandLine.getText());
            outputController.showMessage(out);
        });

        // enter character sent with cursor in text field
        commandLine.setOnAction(event -> {
            String out = fileSystemController.processCommand(commandLine.getText());
            outputController.showMessage(out);
        });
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