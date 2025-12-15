package ch.supsi.fscli.frontend.model;

import ch.supsi.fscli.backend.di.BackendInjector;
import ch.supsi.fscli.frontend.observer.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;

/**
 * Model per la gestione delle preferenze dell'applicazione.
 * Implementa Observable per notificare quando le preferenze vengono salvate.
 */
@Singleton
public class PreferencesModel implements PreferencesModelInterface, Observable {

    private final ch.supsi.fscli.backend.application.preferences.PreferencesControllerInterface backendPreferences;
    private final ObservableSupport observableSupport;

    @Inject
    public PreferencesModel() {
        // Ottieni PreferencesController tramite dependency injection
        this.backendPreferences = BackendInjector.getInstance(ch.supsi.fscli.backend.application.preferences.PreferencesControllerInterface.class);
        this.observableSupport = new ObservableSupport(this);
    }

    @Override
    public Object getPreference(String key) {
        return backendPreferences.getPreference(key);
    }

    @Override
    public void setPreference(String key, Object value) {
        backendPreferences.setPreference(key, value);
    }

    /**
     * Salva le preferenze nel backend e notifica gli observer.
     * Include il percorso del file nel payload dell'evento.
     */
    @Override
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
    @Override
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
