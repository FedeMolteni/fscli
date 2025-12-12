package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.controller.FontController;
import ch.supsi.fscli.frontend.controller.FxmlViewLoader;
import ch.supsi.fscli.frontend.controller.TranslationController;
import ch.supsi.fscli.frontend.model.AbstractModel;
import ch.supsi.fscli.frontend.model.InformationModel;
import ch.supsi.fscli.frontend.model.PreferencesModel;
import ch.supsi.fscli.frontend.observer.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Singleton
public class LogViewFxml implements UncontrolledFxView, VisibleLinesConfigurable, FeedbackView, Observer {

    private static final DateTimeFormatter LOG_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private static LogViewFxml myself;
    private final FontController fontController;
    private final FxmlViewLoader fxmlViewLoader;
    private final InformationModel informationModel;
    private final PreferencesModel preferencesModel;
    private final TranslationController translationController;

    @FXML
    private ScrollPane logScrollPane;

    @FXML
    private TextArea logArea;

    @Inject
    public LogViewFxml(
            FxmlViewLoader fxmlViewLoader,
            FontController fontController,
            InformationModel informationModel,
            PreferencesModel preferencesModel,
            TranslationController translationController) {
        this.fxmlViewLoader = fxmlViewLoader;
        this.fontController = fontController;
        this.informationModel = informationModel;
        this.preferencesModel = preferencesModel;
        this.translationController = translationController;
        fxmlViewLoader.load(this, "/log.fxml");
    }

    @Override
    public void initialize(AbstractModel model) {
        Parent root = fxmlViewLoader.load(this, "/log.fxml");
        fontController.applyFont(root, "log");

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
        informationModel.addObserver(this);
        System.out.println(getClass().getSimpleName() + " registered as observer on InformationModel");

        // Registra come observer di PreferencesModel per eventi Preferences
        preferencesModel.addObserver(this);
        System.out.println(getClass().getSimpleName() + " registered as observer on PreferencesModel");
    }

    @Override
    public void update(Observable source, ObserverEvent event) {
        String time = "[" + formatTimestamp(event.getTimestamp()) + "] ";

        // Reagisce agli eventi ABOUT_DIALOG_OPENED
        if (event.getType() == EventType.ABOUT_DIALOG_OPENED) {
            String message = translationController.translate("log.openedAbout");
            appendMessage(time + message);
        }
        // Reagisce agli eventi HELP_DIALOG_OPENED
        else if (event.getType() == EventType.HELP_DIALOG_OPENED) {
            String message = translationController.translate("log.openedHelp");
            appendMessage(time + message);
        }
        // Reagisce agli eventi PREFERENCES_SAVED
        else if (event.getType() == EventType.PREFERENCES_SAVED) {
            // Estrai il percorso del file dal payload
            String filePath = (String) event.getPayload();
            String message = translationController.translate("log.savedPreferences") + " " + filePath;
            appendMessage(time + message);
        }
        // Reagisce agli eventi PREFERENCES_CANCELLED
        else if (event.getType() == EventType.PREFERENCES_CANCELLED) {
            String message = translationController.translate("log.cancelledPreferences");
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
