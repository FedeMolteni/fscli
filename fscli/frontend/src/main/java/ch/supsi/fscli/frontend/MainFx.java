package ch.supsi.fscli.frontend;

import ch.supsi.fscli.frontend.controller.FileSystemController;
import ch.supsi.fscli.frontend.controller.QuitController;
import ch.supsi.fscli.frontend.model.AbstractModel;
import ch.supsi.fscli.frontend.model.FileSystemModel;
import ch.supsi.fscli.frontend.view.CommandLineViewFxml;
import ch.supsi.fscli.frontend.view.LogViewFxml;
import ch.supsi.fscli.frontend.view.MenuBarViewFxml;
import ch.supsi.fscli.frontend.view.OutputViewFxml;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainFx extends Application {
    private static final int PREF_INSETS_SIZE = 7;
    private static final int PREF_LOG_VIEW_ROW_COUNT = 5;

    private final String applicationTitle;
    private final MenuBarViewFxml menuBarView;
    private final CommandLineViewFxml commandLineView;
    private final OutputViewFxml outputView;
    private final LogViewFxml logView;

    // Usa il singleton FileSystemModel
    private final AbstractModel currentModel = FileSystemModel.getInstance();

    public MainFx() {
        this.applicationTitle = "filesystem command interpreter simulator";

        // FILE MENU
        menuBarView = MenuBarViewFxml.getInstance();
        menuBarView.initialize(null, currentModel);

        // COMMAND LINE
        commandLineView = CommandLineViewFxml.getInstance();
        commandLineView.initialize(FileSystemController.getInstance(), currentModel);

        // OUTPUT VIEW
        outputView = OutputViewFxml.getInstance();
        outputView.initialize(currentModel);

        // LOG VIEW
        logView = LogViewFxml.getInstance();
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
            QuitController quitController = QuitController.getInstance();
            quitController.handleQuit(currentModel);
        });

        // show the primary stage
        primaryStage.show();
    }

    public static void main(String[] args) {
        Application.launch(args);
    }

}
