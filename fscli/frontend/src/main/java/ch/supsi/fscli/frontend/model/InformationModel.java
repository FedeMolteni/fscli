package ch.supsi.fscli.frontend.model;

import ch.supsi.fscli.backend.application.pom.PomInformationControllerInterface;
import ch.supsi.fscli.backend.di.BackendInjector;
import ch.supsi.fscli.frontend.observer.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;

/**
 * Model per le informazioni dell'applicazione (About dialog).
 * Implementa Observable per notificare quando la finestra About viene aperta.
 */
@Singleton
public class InformationModel implements InformationModelInterface, Observable {
    private final PomInformationControllerInterface pomInformationController;
    private final ObservableSupport observableSupport;

    @Inject
    public InformationModel() {
        // Ottieni PomInformationController tramite dependency injection
        pomInformationController = BackendInjector.getInstance(PomInformationControllerInterface.class);
        this.observableSupport = new ObservableSupport(this);
    }

    @Override
    public String getBackendVersion(){
        return pomInformationController.getBackendVersion();
    }

    /**
     * Notifica gli observer che la finestra About è stata aperta.
     */
    @Override
    public void notifyAboutDialogOpened() {
        observableSupport.notifyObservers(new ObserverEvent(EventType.ABOUT_DIALOG_OPENED, null));
    }

    /**
     * Notifica gli observer che la finestra Help è stata aperta.
     */
    @Override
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
