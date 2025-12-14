package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.backend.application.commands.CommandConstants;
import ch.supsi.fscli.frontend.controller.FontController;
import ch.supsi.fscli.frontend.controller.FxmlViewLoader;
import ch.supsi.fscli.frontend.model.AbstractModel;
import ch.supsi.fscli.frontend.model.FileSystemModel;
import ch.supsi.fscli.frontend.observer.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;

import javax.swing.*;

@Singleton
public class OutputViewFxml implements UncontrolledFxView, VisibleLinesConfigurable, Observer {

    private String message;
    private final FileSystemModel fileSystemModel;
    private final FontController fontController;
    private final Parent root;

    @FXML
    private ScrollPane outputScrollPane;

    @FXML
    private TextArea outputArea;

    @Inject
    public OutputViewFxml(FxmlViewLoader fxmlViewLoader, FileSystemModel fileSystemModel, FontController fontController) {
        this.fontController = fontController;
        this.fileSystemModel = fileSystemModel;
        this.root = fxmlViewLoader.load(this, "/output.fxml");
    }

    @Override
    public void initialize(AbstractModel model) {
        fontController.applyFont(root, "output");

        applyVisibleLinesFromPreferences();

        createBehaviour();
        registerObservers();
    }

    private void createBehaviour() {
        outputArea.setEditable(false);
        System.out.println(this.getClass().getSimpleName() + " behaviour's created...");
    }

    @Override
    public Node getNode() {
        return outputScrollPane;
    }

    @Override
    public String getVisibleLinesPreferenceKey() {
        return "output.visible-lines";
    }

    @Override
    public TextArea getTargetTextArea() {
        return outputArea;
    }

    /**
     * Set the output message to s
     * @param s - the message to be set
     */
    public void setMessage(String s) {
        System.out.println("OutputViewFxml.setMessage: " + s);
        message = s;
    }

    @Override
    public void registerObservers() {
        fileSystemModel.addObserver(this);
        System.out.println(getClass().getSimpleName() + " registered as observer on FileSystemModel");
    }

    @Override
    public void update(Observable source, ObserverEvent event) {
        // Reagisce agli eventi COMMAND_EXECUTED
        if (event.getType() == EventType.COMMAND_EXECUTED) {
            String output = (String) event.getPayload();
            if (CommandConstants.CLEAR_OUTPUT_TOKEN.equals(output)) {
                clear();
                return;
            }

            if (output != null && !output.isEmpty()) {
                setMessage(output);
                update();  // Chiama il metodo update sottostante!
            }
        } else {
            // per adesso reagisce sono a eventi COMMAND_EXECUTEDg
        }
    }

    /**
     * Show the current message, one line after the last message
     */
    @Override
    public void update() {
        if (message == null || message.isEmpty()) {
            return;
        }

        outputArea.appendText('\n' + message.trim());

        // Debug log
        System.out.println(this.getClass().getSimpleName() + " updated...");
    }

    /**
     * Pulisce il contenuto dell'output area
     */
    public void clear() {
        outputArea.clear();
    }
}
