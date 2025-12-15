package ch.supsi.fscli.frontend.model;

import ch.supsi.fscli.frontend.observer.Observer;
import ch.supsi.fscli.frontend.observer.ObserverEvent;

/**
 * Interfaccia base per i modelli del frontend.
 */
public interface AbstractModelInterface {
    boolean hasUnsavedChanges();
    void setHasUnsavedChanges(boolean hasUnsavedChanges);
    void addObserver(Observer observer);
    void removeObserver(Observer observer);
    void notifyObservers(ObserverEvent event);
}
