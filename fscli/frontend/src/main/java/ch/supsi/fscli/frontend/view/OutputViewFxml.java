package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.controller.FxmlViewLoader;
import ch.supsi.fscli.frontend.controller.FrontendPreferencesController;
import ch.supsi.fscli.frontend.model.AbstractModel;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;

public class OutputViewFxml implements UncontrolledFxView, VisibleLinesConfigurable {

    private static OutputViewFxml myself;
    private AbstractModel filesystemModel;
    private final FrontendPreferencesController preferencesController =
            FrontendPreferencesController.getInstance();

    //private final FileSystemController fileSystemController;
    private String message;

    @FXML
    private ScrollPane outputScrollPane;

    @FXML
    private TextArea outputArea;

    private OutputViewFxml() {}

    public static OutputViewFxml getInstance() {
        if (myself == null) {
            myself = new OutputViewFxml();
            FxmlViewLoader.getInstance().load(myself, "/output.fxml");
        }

        return myself;
    }

    @Override
    public void initialize(AbstractModel model) {
        applyVisibleLinesFromPreferences();

        filesystemModel = model;

        createBehaviour();
    }

    private void createBehaviour() {
        outputArea.setEditable(false);
        System.out.println(this.getClass().getSimpleName() + " behaviour's created...");
    }

    @Override
    public Node getNode() {
        return outputScrollPane;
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
        System.out.println(this.getClass().getSimpleName() + " updated..." + System.currentTimeMillis());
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
        message = s;
    }
}
