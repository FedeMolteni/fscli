package ch.supsi.fscli.frontend.view;

public interface DataView {

    /**
     * Aggiorna la view.
     * Metodo mantenuto per backward compatibility.
     */
    void update();

    /**
     * Registra observer per eventi del model.
     * Le view che vogliono osservare il model possono implementare questo metodo
     * per registrarsi come observer durante l'inizializzazione.
     */
    default void registerObservers() {
        // Default: nessun observer registrato
    }

}
