package ch.supsi.fscli.frontend.model;

import ch.supsi.fscli.backend.application.pom.PomInformationController;
import ch.supsi.fscli.frontend.observer.*;

/**
 * Model per le informazioni dell'applicazione (About dialog).
 * Implementa Observable per notificare quando la finestra About viene aperta.
 */
public class InformationModel implements Observable {
    private static InformationModel myself;
    private final PomInformationController pomInformationController;
    private final ObservableSupport observableSupport;

    protected InformationModel() {
        pomInformationController = PomInformationController.getInstance();
        this.observableSupport = new ObservableSupport(this);
    }

    public static InformationModel getInstance() {
        if (myself == null) {
            myself = new InformationModel();
        }

        return myself;
    }

    public String getBackendVersion(){
        return pomInformationController.getBackendVersion();
    }

    /**
     * Notifica gli observer che la finestra About è stata aperta.
     */
    public void notifyAboutDialogOpened() {
        observableSupport.notifyObservers(new ObserverEvent(EventType.ABOUT_DIALOG_OPENED, null));
    }

    /**
     * Notifica gli observer che la finestra Help è stata aperta.
     */
    public void notifyHelpDialogOpened() {
        observableSupport.notifyObservers(new ObserverEvent(EventType.HELP_DIALOG_OPENED, null));
    }

    // Implementazione Observable

    @Override
    public void addObserver(Observer observer) {
        observableSupport.addObserver(observer);
    }

    @Override
    public void removeObserver(Observer observer) {
        observableSupport.removeObserver(observer);
    }

    @Override
    public void notifyObservers(ObserverEvent event) {
        observableSupport.notifyObservers(event);
    }
}
