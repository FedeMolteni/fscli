package ch.supsi.fscli.frontend.observer;

/**
 * Evento inviato da un Observable ai suoi Observer.
 * Contiene il tipo di evento e un payload opzionale con i dati dell'evento.
 */
public class ObserverEvent {
    private final EventType type;
    private final Object payload;
    private final long timestamp;

    /**
     * Costruisce un nuovo evento observer.
     *
     * @param type - il tipo di evento
     * @param payload - i dati associati all'evento (può essere null)
     */
    public ObserverEvent(EventType type, Object payload) {
        this.type = type;
        this.payload = payload;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Restituisce il tipo di evento.
     *
     * @return il tipo di evento
     */
    public EventType getType() {
        return type;
    }

    /**
     * Restituisce il payload dell'evento.
     *
     * @return il payload (può essere null)
     */
    public Object getPayload() {
        return payload;
    }

    /**
     * Restituisce il timestamp di quando l'evento è stato creato.
     *
     * @return timestamp in millisecondi
     */
    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "ObserverEvent{" +
                "type=" + type +
                ", payload=" + payload +
                ", timestamp=" + timestamp +
                '}';
    }
}
