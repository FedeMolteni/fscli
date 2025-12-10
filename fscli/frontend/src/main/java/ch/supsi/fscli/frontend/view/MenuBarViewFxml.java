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
import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;

@Singleton
public class MenuBarViewFxml implements ControlledFxView {

    private AbstractModel filesystemModel;
    private final FeedbackController feedbackController;
    private final QuitController quitController;
    private final NewFileSystemController newFileSystemController;
    private final OpenFileSystemController openFileSystemController;
    private final SaveFileSystemController saveFileSystemController;
    private final Provider<PreferencesViewFxml> preferencesViewProvider;
    private final Provider<AboutView> aboutViewProvider;
    private final Provider<HelpView> helpViewProvider;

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

    @Inject
    public MenuBarViewFxml(
            FxmlViewLoader fxmlViewLoader,
            FeedbackController feedbackController,
            QuitController quitController,
            NewFileSystemController newFileSystemController,
            OpenFileSystemController openFileSystemController,
            SaveFileSystemController saveFileSystemController,
            Provider<PreferencesViewFxml> preferencesViewProvider,
            Provider<AboutView> aboutViewProvider,
            Provider<HelpView> helpViewProvider) {
        this.feedbackController = feedbackController;
        this.quitController = quitController;
        this.newFileSystemController = newFileSystemController;
        this.openFileSystemController = openFileSystemController;
        this.saveFileSystemController = saveFileSystemController;
        this.preferencesViewProvider = preferencesViewProvider;
        this.aboutViewProvider = aboutViewProvider;
        this.helpViewProvider = helpViewProvider;
        fxmlViewLoader.load(this, "/menubar.fxml");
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
            newFileSystemController.handleNew(filesystemModel);
        });

        // open
        openMenuItem.setOnAction(event -> {
            openFileSystemController.handleOpen(filesystemModel);
        });

        // save
        saveMenuItem.setOnAction(event -> {
            saveFileSystemController.handleSave();
        });

        // saveAs
        saveAsMenuItem.setOnAction(event -> {
            saveFileSystemController.handleSaveAs();
        });

        // quit
        this.quitMenuItem.setOnAction(event -> {
            quitController.handleQuit(filesystemModel);
        });

        // about
        aboutMenuItem.setOnAction(event -> {
            AboutView aboutView = aboutViewProvider.get();
            aboutView.showAboutDialog();
        });

        // preferences
        preferencesMenuItem.setOnAction(event -> {
            feedbackController.appendLocalizedMessage("log.openedPreferences");
            PreferencesViewFxml preferencesDialog = preferencesViewProvider.get();
            preferencesDialog.showDialog();
        });

        // help
        helpMenuItem.setOnAction(event -> {
            HelpView helpView = helpViewProvider.get();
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
