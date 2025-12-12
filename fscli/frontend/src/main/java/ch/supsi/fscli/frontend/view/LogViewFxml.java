package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.controller.FontController;
import ch.supsi.fscli.frontend.controller.FxmlViewLoader;
import ch.supsi.fscli.frontend.controller.TranslationController;
import ch.supsi.fscli.frontend.model.AbstractModel;
import ch.supsi.fscli.frontend.model.InformationModel;
import ch.supsi.fscli.frontend.model.PreferencesModel;
import ch.supsi.fscli.frontend.observer.*;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class LogViewFxml implements UncontrolledFxView, VisibleLinesConfigurable, FeedbackView, Observer {

    private static final DateTimeFormatter LOG_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private static LogViewFxml myself;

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

        createBehaviour();
        registerObservers();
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
        if (message != null && !message.isEmpty()) {
            logArea.appendText(message + '\n');
            System.out.println("LogViewFxml.appendMessage: " + message);
        }
    }

    private String formatTimestamp(long timestamp) {
        LocalDateTime dateTime = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(timestamp),
                ZoneId.systemDefault()
        );
        return dateTime.format(LOG_TIME_FORMATTER);
    }

    // Implementazione Observer

    @Override
    public void registerObservers() {
        // Registra come observer di InformationModel per eventi About
        InformationModel.getInstance().addObserver(this);
        System.out.println(getClass().getSimpleName() + " registered as observer on InformationModel.getInstance()");

        // Registra come observer di PreferencesModel per eventi Preferences
        PreferencesModel.getInstance().addObserver(this);
        System.out.println(getClass().getSimpleName() + " registered as observer on PreferencesModel.getInstance()");
    }

    @Override
    public void update(Observable source, ObserverEvent event) {
        TranslationController translations = TranslationController.getInstance();

        String time = "[" + formatTimestamp(event.getTimestamp()) + "] ";

        // Reagisce agli eventi ABOUT_DIALOG_OPENED
        if (event.getType() == EventType.ABOUT_DIALOG_OPENED) {
            String message = translations.translate("log.openedAbout");
            appendMessage(time + message);
        }
        // Reagisce agli eventi HELP_DIALOG_OPENED
        else if (event.getType() == EventType.HELP_DIALOG_OPENED) {
            String message = translations.translate("log.openedHelp");
            appendMessage(time + message);
        }
        // Reagisce agli eventi PREFERENCES_SAVED
        else if (event.getType() == EventType.PREFERENCES_SAVED) {
            // Estrai il percorso del file dal payload
            String filePath = (String) event.getPayload();
            String message = translations.translate("log.savedPreferences") + " " + filePath;
            appendMessage(time + message);
        }
        // Reagisce agli eventi PREFERENCES_CANCELLED
        else if (event.getType() == EventType.PREFERENCES_CANCELLED) {
            String message = translations.translate("log.cancelledPreferences");
            appendMessage(time + message);
        }
    }

    @Override
    public String getVisibleLinesPreferenceKey() {
        return "log.visible-lines";
    }

    @Override
    public TextArea getTargetTextArea() {
        return logArea;
    }

    /**
     * Pulisce il contenuto del log area
     */
    public void clear() {
        logArea.clear();
    }
}
