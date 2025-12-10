package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.controller.PreferencesController;
import ch.supsi.fscli.frontend.controller.EventHandler;
import ch.supsi.fscli.frontend.controller.FeedbackController;
import ch.supsi.fscli.frontend.controller.FxmlViewLoader;
import ch.supsi.fscli.frontend.controller.QuitController;
import ch.supsi.fscli.frontend.controller.NewFileSystemController;
import ch.supsi.fscli.frontend.controller.OpenFileSystemController;
import ch.supsi.fscli.frontend.controller.SaveFileSystemController;
import ch.supsi.fscli.frontend.model.AbstractModel;
import ch.supsi.fscli.frontend.view.LogViewFxml;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;

import java.io.IOException;
import java.net.URL;
import java.util.Locale;
import java.util.ResourceBundle;

public class MenuBarViewFxml implements ControlledFxView {

    private static MenuBarViewFxml myself;

    //private FileSystemController fileSystemController;
    private AbstractModel filesystemModel;
    private static final PreferencesController preferencesController = PreferencesController.getInstance();
    private final FeedbackController feedbackController = FeedbackController.getInstance();

    @FXML
    private MenuBar menuBar;

    @FXML
    private Menu fileMenu;
    @FXML
    private Menu editMenu;
    @FXML
    private Menu helpMenu;

    @FXML
    private MenuItem newMenuItem;
    @FXML
    private MenuItem openMenuItem;
    @FXML
    private MenuItem saveMenuItem;
    @FXML
    private MenuItem saveAsMenuItem;
    @FXML
    private MenuItem quitMenuItem;
    @FXML
    private MenuItem preferencesMenuItem;
    @FXML
    private MenuItem aboutMenuItem;
    @FXML
    private MenuItem helpMenuItem;

    private MenuBarViewFxml() {}

    public static MenuBarViewFxml getInstance() {
        if (myself == null) {
            myself = new MenuBarViewFxml();
            FxmlViewLoader.getInstance().load(myself, "/menubar.fxml");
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
        // add here event handlers for all necessary menu items

        // new
        newMenuItem.setOnAction(event -> {
            NewFileSystemController newController = NewFileSystemController.getInstance();
            newController.handleNew(filesystemModel);
        });

        // open
        openMenuItem.setOnAction(event -> {
            OpenFileSystemController openController = OpenFileSystemController.getInstance();
            openController.handleOpen(filesystemModel);
        });

        // save
        saveMenuItem.setOnAction(event -> {
            SaveFileSystemController saveController = SaveFileSystemController.getInstance();
            saveController.handleSave();
        });

        // saveAs
        saveAsMenuItem.setOnAction(event -> {
            SaveFileSystemController saveController = SaveFileSystemController.getInstance();
            saveController.handleSaveAs();
        });

        // quit
        this.quitMenuItem.setOnAction(event -> {
            QuitController quitController = QuitController.getInstance();
            quitController.handleQuit(filesystemModel);
        });

        // about
        aboutMenuItem.setOnAction(event -> {
            AboutView aboutView = new AboutView();
            aboutView.showAboutDialog();
        });

        // preferences
        preferencesMenuItem.setOnAction(event -> {
            feedbackController.appendLocalizedMessage("log.openedPreferences");
            PreferencesViewFxml preferencesDialog = new PreferencesViewFxml();
            preferencesDialog.showDialog();
        });

        // help
        helpMenuItem.setOnAction(event -> {
            HelpView helpView = new HelpView();
            helpView.showHelpDialog();
        });


        System.out.println(this.getClass().getSimpleName() + " behaviour's created...");
    }

    @Override
    public Node getNode() {
        return this.menuBar;
    }

    @Override
    public void update() {
        // get your data from the model, if needed
        // then update this view here
        System.out.println(this.getClass().getSimpleName() + " updated..." + System.currentTimeMillis());
    }

}
