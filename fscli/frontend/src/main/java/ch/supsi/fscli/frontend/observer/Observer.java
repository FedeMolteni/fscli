package ch.supsi.fscli.frontend.observer;

/**
 * Interfaccia Observer.
 * Gli oggetti che implementano questa interfaccia possono essere notificati
 * quando un Observable cambia stato.
 */
public interface Observer {
    /**
     * Chiamato quando l'Observable notifica un cambiamento.
     *
     * @param source - l'Observable che ha generato la notifica
     * @param event - evento con tipo e payload contenente i dati del cambiamento
     */
    void update(Observable source, ObserverEvent event);
}
