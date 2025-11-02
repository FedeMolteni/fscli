package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.backend.application.PreferencesController;
import ch.supsi.fscli.frontend.controller.FxmlViewLoader;
import ch.supsi.fscli.frontend.model.AbstractModel;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;

public class LogViewFxml implements UncontrolledFxView {

    private static LogViewFxml myself;
    private AbstractModel filesystemModel;

    @FXML
    private ScrollPane logScrollPane;

    @FXML
    private TextArea logArea;

    private LogViewFxml() {}

    public static LogViewFxml getInstance() {
        if (myself == null) {
            myself = new LogViewFxml();

            Parent root = FxmlViewLoader.getInstance().load(myself, "/log.fxml");

            // Get font family & size, then apply them
            String fontFamily = (String) PreferencesController.getInstance().getPreference("log.font-family");
            double fontSize = Double.parseDouble((String) PreferencesController.getInstance().getPreference("log.font-size"));
            FontController.getInstance().applyFont(root, fontFamily, fontSize);
        }
        return myself;
    }

    @Override
    public void initialize(AbstractModel model) {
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
}
