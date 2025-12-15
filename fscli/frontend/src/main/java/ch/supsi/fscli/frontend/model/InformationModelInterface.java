package ch.supsi.fscli.frontend.model;

import ch.supsi.fscli.frontend.observer.Observer;
import ch.supsi.fscli.frontend.observer.ObserverEvent;

/**
 * Interfaccia per il modello delle informazioni (About/Help).
 */
public interface InformationModelInterface {
    String getBackendVersion();
    void notifyAboutDialogOpened();
    void notifyHelpDialogOpened();
    void addObserver(Observer observer);
    void removeObserver(Observer observer);
    void notifyObservers(ObserverEvent event);
}
