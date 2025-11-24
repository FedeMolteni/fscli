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

    @Override
    public void update() {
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
}