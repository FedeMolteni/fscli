package ch.supsi.fscli.frontend.model;

import ch.supsi.fscli.frontend.observer.*;

/**
 * Classe base per i modelli del frontend.
 * Implementa Observable per permettere alle view di osservare i cambiamenti di stato.
 */
public abstract class AbstractModel implements AbstractModelInterface, Observable {
    private boolean hasUnsavedChanges = false;

    // Observer support per gestire la lista di observer
    private final ObservableSupport observableSupport;

    protected AbstractModel() {
        this.observableSupport = new ObservableSupport(this);
    }

    @Override
    public boolean hasUnsavedChanges() {
        return hasUnsavedChanges;
    }

    /**
     * Imposta il flag hasUnsavedChanges e notifica gli observer se il valore cambia.
     *
     * @param hasUnsavedChanges - nuovo valore del flag
     */
    @Override
    public void setHasUnsavedChanges(boolean hasUnsavedChanges) {
        if (this.hasUnsavedChanges != hasUnsavedChanges) {
            this.hasUnsavedChanges = hasUnsavedChanges;
            notifyEvent(EventType.UNSAVED_CHANGES_TOGGLED, hasUnsavedChanges);
        }
    }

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

    /**
     * Metodo helper per le sottoclassi per notificare eventi in modo semplice.
     *
     * @param type - il tipo di evento
     * @param payload - i dati associati all'evento
     */
    protected void notifyEvent(EventType type, Object payload) {
        notifyObservers(new ObserverEvent(type, payload));
    }
}
