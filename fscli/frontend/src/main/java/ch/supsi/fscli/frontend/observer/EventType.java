package ch.supsi.fscli.frontend.observer;

/**
 * Enum che definisce tutti i tipi di eventi disponibili nel sistema observer.
 * Ogni tipo di evento rappresenta un cambiamento specifico nello stato dell'applicazione.
 */
public enum EventType {
    /**
     * Evento emesso quando un comando è stato eseguito.
     * Payload: String (output del comando)
     */
    COMMAND_EXECUTED,

    /**
     * Evento emesso quando il filesystem è stato modificato.
     * Payload: String (comando che ha causato la modifica)
     */
    FILESYSTEM_CHANGED,

    /**
     * Evento emesso quando il flag hasUnsavedChanges cambia stato.
     * Payload: Boolean (nuovo valore del flag)
     */
    UNSAVED_CHANGES_TOGGLED,

    /**
     * Evento emesso quando viene aggiunto un messaggio di feedback generico.
     * Payload: String (messaggio di feedback)
     */
    FEEDBACK_MESSAGE,

    /**
     * Evento emesso quando viene aggiunto un messaggio di feedback localizzato.
     * Payload: String (messaggio tradotto)
     */
    LOCALIZED_FEEDBACK,

    /**
     * Evento emesso quando una preferenza viene aggiornata (futuro).
     * Payload: Map.Entry<String, Object> (chiave e nuovo valore)
     */
    PREFERENCE_UPDATED,

    /**
     * Evento emesso quando la lingua dell'applicazione cambia (futuro).
     * Payload: String (nuovo language tag)
     */
    LANGUAGE_CHANGED,

    /**
     * Evento emesso quando la finestra About viene aperta.
     * Payload: null
     */
    ABOUT_DIALOG_OPENED,

    /**
     * Evento emesso quando la finestra Help viene aperta.
     * Payload: null
     */
    HELP_DIALOG_OPENED,

    /**
     * Evento emesso quando le preferenze vengono salvate con successo.
     * Payload: String (percorso del file preferences.properties)
     */
    PREFERENCES_SAVED,

    /**
     * Evento emesso quando l'utente annulla le modifiche alle preferenze.
     * Payload: null
     */
    PREFERENCES_CANCELLED
}
