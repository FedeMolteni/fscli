package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.controller.FontController;
import ch.supsi.fscli.frontend.controller.FrontendTranslationController;
import ch.supsi.fscli.frontend.controller.FxmlViewLoader;
import ch.supsi.fscli.frontend.event.CommandParsedEvent;
import ch.supsi.fscli.frontend.event.OpenHelpEvent;
import ch.supsi.fscli.frontend.event.OpenPreferencesEvent;
import ch.supsi.fscli.frontend.model.AbstractModel;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;

import java.beans.PropertyChangeEvent;

public class LogViewFxml extends AbstractView implements FeedbackView {

    private static LogViewFxml myself; // singleton!
    private final FrontendTranslationController localizationHandler; // it's a controller!

    @FXML
    private ScrollPane logScrollPane;

    @FXML
    private TextArea logArea;

    private LogViewFxml(FrontendTranslationController localizationHandler, AbstractModel filesystemModel) {
        super(filesystemModel);
        this.localizationHandler = localizationHandler;
    }

    // factory method
    public static LogViewFxml getInstance(FrontendTranslationController localizationHandler, AbstractModel filesystemModel) {
        // first time
        if (myself == null) {
            myself = new LogViewFxml(localizationHandler, filesystemModel);
            Parent root = FxmlViewLoader.getInstance().load(myself, "/log.fxml");

            // create behavior
            myself.createBehavior(root);
        }
        return myself;
    }

    private void createBehavior(Parent root) {
        FontController.applyFont(root, "log");
        logArea.setEditable(false);
    }

    public Node getNode() {
        return logScrollPane;
    }

    @Override
    public void appendMessage(String message) {
        System.out.println(message);
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        if (event instanceof CommandParsedEvent) {
            // String localizedMessage = localizationHandler.translate(event.getPropertyName());
            logArea.appendText("here call the Translation Controller and the corresponding command! \n");
        } else if (event instanceof OpenHelpEvent) {
            System.out.println("LogViewFxml got an OpenHelpEvent");
            logArea.appendText(localizationHandler.translate(event.getPropertyName()) + "\n");
        } else if (event instanceof OpenPreferencesEvent) {
            System.out.println("LogViewFxml got an OpenPreferencesEvent");
            logArea.appendText(localizationHandler.translate(event.getPropertyName()) + "\n");
        } else {
            // any other event
            // ...
        }
    }
}