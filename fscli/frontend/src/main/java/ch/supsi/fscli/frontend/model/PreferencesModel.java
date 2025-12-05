package ch.supsi.fscli.frontend.model;

import ch.supsi.fscli.frontend.observer.*;

/**
 * Model per la gestione delle preferenze dell'applicazione.
 * Implementa Observable per notificare quando le preferenze vengono salvate.
 */
public class PreferencesModel implements Observable {
    private static PreferencesModel instance;

    private final ch.supsi.fscli.backend.application.preferences.PreferencesController backendPreferences;
    private final ObservableSupport observableSupport;

    private PreferencesModel() {
        this.backendPreferences = ch.supsi.fscli.backend.application.preferences.PreferencesController.getInstance();
        this.observableSupport = new ObservableSupport(this);
    }

    public static PreferencesModel getInstance() {
        if (instance == null) {
            instance = new PreferencesModel();
        }
        return instance;
    }

    public Object getPreference(String key) {
        return backendPreferences.getPreference(key);
    }

    public void setPreference(String key, Object value) {
        backendPreferences.setPreference(key, value);
    }

    /**
     * Salva le preferenze nel backend e notifica gli observer.
     */
    public void savePreferences() {
        backendPreferences.savePreferences();

        // Notifica observers che le preferenze sono state salvate
        observableSupport.notifyObservers(new ObserverEvent(EventType.PREFERENCES_SAVED, null));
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
