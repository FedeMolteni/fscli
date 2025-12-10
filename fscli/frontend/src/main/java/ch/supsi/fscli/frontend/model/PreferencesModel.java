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
     * Include il percorso del file nel payload dell'evento.
     */
    public void savePreferences() {
        backendPreferences.savePreferences();

        // Ottieni il percorso del file delle preferenze
        String filePath = ch.supsi.fscli.backend.business.preferences.PreferencesConstants.getPreferencesFilePath();

        // Notifica observers con il percorso come payload
        observableSupport.notifyObservers(new ObserverEvent(EventType.PREFERENCES_SAVED, filePath));
    }

    /**
     * Notifica gli observer che l'utente ha annullato le modifiche alle preferenze.
     */
    public void notifyCancelled() {
        observableSupport.notifyObservers(new ObserverEvent(EventType.PREFERENCES_CANCELLED, null));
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
