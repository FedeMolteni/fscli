package ch.supsi.fscli.frontend.controller;

/**
 * Interfaccia per il controller dell'output.
 *
 * @deprecated Con l'implementazione del pattern Observer, OutputViewFxml
 *             osserva direttamente FileSystemModel e si aggiorna automaticamente.
 */
@Deprecated
public interface OutputControllerInterface {
    void showMessage(String s);
}
