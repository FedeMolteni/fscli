package ch.supsi.fscli.frontend.observer;

/**
 * Interfaccia Observable del pattern Observer (GoF).
 * Gli oggetti che implementano questa interfaccia possono essere osservati
 * da uno o più Observer che verranno notificati quando lo stato cambia.
 */
public interface Observable {
    /**
     * Registra un observer per ricevere notifiche.
     *
     * @param observer - l'observer da registrare
     */
    void addObserver(Observer observer);

    /**
     * Rimuove un observer dalla lista di notifica.
     *
     * @param observer - l'observer da rimuovere
     */
    void removeObserver(Observer observer);

    /**
     * Notifica tutti gli observer registrati con un evento.
     *
     * @param event - l'evento da inviare agli observer
     */
    void notifyObservers(ObserverEvent event);
}
