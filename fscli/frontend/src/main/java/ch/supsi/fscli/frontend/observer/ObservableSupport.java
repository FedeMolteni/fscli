package ch.supsi.fscli.frontend.observer;

import javafx.application.Platform;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Classe helper per implementare l'interfaccia Observable.
 * Gestisce la lista di observer e fornisce metodi thread-safe per notificarli.
 * Utilizza CopyOnWriteArrayList per garantire thread-safety durante l'iterazione
 * e Platform.runLater() per garantire che le notifiche avvengano sul JavaFX Application Thread.
 */
public class ObservableSupport {
    private final List<Observer> observers = new CopyOnWriteArrayList<>();
    private final Observable source;

    /**
     * Costruisce un nuovo ObservableSupport.
     *
     * @param source - l'oggetto Observable che sarà la sorgente degli eventi
     */
    public ObservableSupport(Observable source) {
        this.source = source;
    }

    /**
     * Aggiunge un observer alla lista.
     * Se l'observer è null o già presente, non viene aggiunto.
     *
     * @param observer - l'observer da aggiungere
     */
    public void addObserver(Observer observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        } else {
            System.err.println("ObservableSupport: observer already registered or null!");
        }
    }

    /**
     * Rimuove un observer dalla lista.
     *
     * @param observer - l'observer da rimuovere
     */
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    /**
     * Notifica tutti gli observer registrati con un evento.
     * Le notifiche vengono eseguite sul JavaFX Application Thread tramite Platform.runLater()
     * per evitare problemi di threading con l'UI.
     *
     * Eventuali eccezioni lanciate dagli observer vengono catturate e loggato su stderr
     * per evitare che un observer malfunzionante blocchi gli altri.
     *
     * @param event - l'evento da inviare agli observer
     */
    public void notifyObservers(ObserverEvent event) {
        System.out.println("notifyObservers invoked!!!");
        System.out.println("the registered observers are: " + getObserverCount() + " --> " + observers);
        // Esegui su JavaFX Application Thread per evitare threading issues
        Platform.runLater(() -> {
            for (Observer observer : observers) {
                try {
                    System.out.println("Notifying observer: " + observer.getClass().getSimpleName() + ", with event: " + event);
                    observer.update(source, event);
                } catch (Exception e) {
                    System.err.println("Error notifying observer: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Restituisce il numero di observer attualmente registrati.
     *
     * @return numero di observer
     */
    public int getObserverCount() {
        return observers.size();
    }
}
