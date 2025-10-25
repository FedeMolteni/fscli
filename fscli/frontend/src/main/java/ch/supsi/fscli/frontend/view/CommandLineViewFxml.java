package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.backend.application.PreferencesController;
import ch.supsi.fscli.frontend.controller.EventHandler;
import ch.supsi.fscli.frontend.model.AbstractModel;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.net.URL;
import java.util.Locale;
import java.util.ResourceBundle;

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

            try {
                URL fxmlUrl = CommandLineViewFxml.class.getResource("/commandline.fxml");
                if (fxmlUrl != null) {
                    FXMLLoader fxmlLoader = new FXMLLoader(fxmlUrl);

                    Locale currentLocale = Locale.forLanguageTag(preferencesController.getPreference("language-tag").toString());
                    ResourceBundle bundle = ResourceBundle.getBundle("i18n.labels", currentLocale);
                    fxmlLoader.setResources(bundle);

                    fxmlLoader.setController(myself);
                    fxmlLoader.load();
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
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