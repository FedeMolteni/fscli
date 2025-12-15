package ch.supsi.fscli.frontend.model;

import ch.supsi.fscli.frontend.observer.Observer;
import ch.supsi.fscli.frontend.observer.ObserverEvent;

/**
 * Interfaccia per il modello delle preferenze.
 */
public interface PreferencesModelInterface {
    Object getPreference(String key);
    void setPreference(String key, Object value);
    void savePreferences();
    void notifyCancelled();
    void addObserver(Observer observer);
    void removeObserver(Observer observer);
    void notifyObservers(ObserverEvent event);
}
