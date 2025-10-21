package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.backend.application.PreferencesController;
import ch.supsi.fscli.backend.application.TranslationsController;
import ch.supsi.fscli.frontend.controller.EventHandler;
import ch.supsi.fscli.frontend.controller.QuitController;
import ch.supsi.fscli.frontend.model.AbstractModel;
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

    //private FilesystemEventHandler FilesystemEventHandler;
    private AbstractModel filesystemModel;
    private static final TranslationsController translationsController = TranslationsController.getInstance();
    private static final PreferencesController preferencesController = PreferencesController.getInstance();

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

            try {
                URL fxmlUrl = MenuBarViewFxml.class.getResource("/menubar.fxml");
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
        this.createBehaviour();
        //this.filesystemEventHandler = (FilesystemEventHandler) eventHandler;
        this.filesystemModel = model;
    }

    private void createBehaviour() {
        System.out.println(this.getClass().getSimpleName() + " behaviour's created...");

        // new
        //this.newMenuItem.setOnAction(event -> this.filesystemEventHandler.newGame());

        // save
        //this.saveMenuItem.setOnAction(event -> this.filesystemEventHandler.save());

        // quit
        this.quitMenuItem.setOnAction(event -> {
            System.out.println("Quit selected from menu.");

            QuitController quitController = QuitController.getInstance();
            quitController.handleQuit(filesystemModel); // usa il model passato da initialize()
        });

        // add event handlers for all necessary menu items
        // ...

        aboutMenuItem.setOnAction(event -> {
            AboutView aboutView = new AboutView();
            aboutView.showAboutDialog();
        });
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
