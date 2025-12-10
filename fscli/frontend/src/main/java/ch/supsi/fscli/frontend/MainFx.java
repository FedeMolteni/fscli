package ch.supsi.fscli.frontend;

import ch.supsi.fscli.frontend.controller.FileSystemController;
import ch.supsi.fscli.frontend.controller.QuitController;
import ch.supsi.fscli.frontend.di.GuiceInjectorProvider;
import ch.supsi.fscli.frontend.model.AbstractModel;
import ch.supsi.fscli.frontend.model.FileSystemModel;
import ch.supsi.fscli.frontend.view.CommandLineViewFxml;
import ch.supsi.fscli.frontend.view.LogViewFxml;
import ch.supsi.fscli.frontend.view.MenuBarViewFxml;
import ch.supsi.fscli.frontend.view.OutputViewFxml;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainFx extends Application {

    private final String applicationTitle;
    private MenuBarViewFxml menuBarView;
    private CommandLineViewFxml commandLineView;
    private OutputViewFxml outputView;
    private LogViewFxml logView;
    private FileSystemModel currentModel;
    private FileSystemController fileSystemController;
    private QuitController quitController;

    public MainFx() {
        this.applicationTitle = "filesystem command interpreter simulator";
    }

    @Override
    public void init() throws Exception {
        super.init();

        // Initialize Guice Dependency Injection
        GuiceInjectorProvider.initialize();

        // Get instances from Guice Injector
        currentModel = GuiceInjectorProvider.getInstance(FileSystemModel.class);
        fileSystemController = GuiceInjectorProvider.getInstance(FileSystemController.class);
        quitController = GuiceInjectorProvider.getInstance(QuitController.class);
        menuBarView = GuiceInjectorProvider.getInstance(MenuBarViewFxml.class);
        commandLineView = GuiceInjectorProvider.getInstance(CommandLineViewFxml.class);
        outputView = GuiceInjectorProvider.getInstance(OutputViewFxml.class);
        logView = GuiceInjectorProvider.getInstance(LogViewFxml.class);

        // Initialize views with their dependencies
        menuBarView.initialize(null, currentModel);
        commandLineView.initialize(fileSystemController, currentModel);
        outputView.initialize(currentModel);
        logView.initialize(currentModel);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        // vertical pane to hold the menu bar and the command line
        VBox top = new VBox(
                menuBarView.getNode(),
                commandLineView.getNode()
        );

        // root pane
        BorderPane rootPane = new BorderPane();
        rootPane.setTop(top);
        rootPane.setCenter(outputView.getNode());
        rootPane.setBottom(logView.getNode());

        // scene
        Scene mainScene = new Scene(rootPane);

        // put the scene onto the primary stage
        primaryStage.setTitle(this.applicationTitle);
        primaryStage.setResizable(true);
        primaryStage.setScene(mainScene);

        // handle window close request (alt + f4)
        Platform.setImplicitExit(false);
        primaryStage.setOnCloseRequest(e -> {
            // ignore close request
            e.consume();
            quitController.handleQuit(currentModel);
        });

        // show the primary stage
        primaryStage.show();
    }

    public static void main(String[] args) {
        Application.launch(args);
    }

}
