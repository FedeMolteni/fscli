package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.controller.FontController;
import ch.supsi.fscli.frontend.controller.FxmlViewLoader;
import ch.supsi.fscli.frontend.controller.FrontendPreferencesController;
import ch.supsi.fscli.frontend.model.AbstractModel;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;

public class LogViewFxml implements UncontrolledFxView, FeedbackView {
public class LogViewFxml implements UncontrolledFxView, VisibleLinesConfigurable {

    private static LogViewFxml myself;
    private AbstractModel filesystemModel;
    private final FrontendPreferencesController preferencesController =
            FrontendPreferencesController.getInstance();


    @FXML
    private ScrollPane logScrollPane;

    @FXML
    private TextArea logArea;

    private LogViewFxml() {}

    public static LogViewFxml getInstance() {
        if (myself == null) {
            myself = new LogViewFxml();
            FxmlViewLoader.getInstance().load(myself, "/log.fxml");
        }
        return myself;
    }

    @Override
    public void initialize(AbstractModel model) {
        Parent root = FxmlViewLoader.getInstance().load(myself, "/log.fxml");
        FontController.applyFont(root, "log");

        applyVisibleLinesFromPreferences();

        filesystemModel = model;
        createBehaviour();
    }

    private void createBehaviour() {
        logArea.setEditable(false);
        System.out.println(this.getClass().getSimpleName() + " behaviour's created...");
    }

    @Override
    public Node getNode() {
        return logScrollPane;
    }

    @Override
    public void update() {
        System.out.println(this.getClass().getSimpleName() + " updated..." + System.currentTimeMillis());
    }

    @Override
    public void appendMessage(String message) {
        System.out.println(message);
    }

    @Override
    public String getVisibleLinesPreferenceKey() {
        return "log.visible-lines";
    }

    @Override
    public TextArea getTargetTextArea() {
        return logArea;
    }
}
