package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.frontend.view.OutputViewFxml;

/**
 * Controller per la gestione dell'output.
 *
 * @deprecated Con l'implementazione del pattern Observer, OutputViewFxml
 *             osserva direttamente FileSystemModel e si aggiorna automaticamente
 *             quando viene emesso l'evento COMMAND_EXECUTED.
 *             Questo controller è mantenuto per backward compatibility ma
 *             non è più necessario per il normale flusso dell'applicazione.
 */
@Deprecated
public class OutputController {

    private static OutputController myself;

    private final OutputViewFxml outputViewFxml;

    private OutputController() {
        outputViewFxml = OutputViewFxml.getInstance();
    }

    public static OutputController getInstance() {
        if (myself == null) {
            myself = new OutputController();
            FxmlViewLoader.getInstance().load(myself, "/commandline.fxml");
        }

        return myself;
    }

    /**
     * Show a message in the output area
     * @param s - message to be shown
     */
    public void showMessage(String s) {
        if (s == null || s.isEmpty()) {
            return;
        }

        outputViewFxml.setMessage(s);
        outputViewFxml.update();
    }

}
