package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.frontend.view.OutputViewFxml;
import com.google.inject.Inject;
import com.google.inject.Singleton;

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
@Singleton
public class OutputController implements OutputControllerInterface {

    private final OutputViewFxml outputViewFxml;

    @Inject
    public OutputController(OutputViewFxml outputViewFxml) {
        this.outputViewFxml = outputViewFxml;
    }

    /**
     * Show a message in the output area
     * @param s - message to be shown
     */
    @Override
    public void showMessage(String s) {
        if (s == null || s.isEmpty()) {
            return;
        }

        outputViewFxml.setMessage(s);
        outputViewFxml.update();
    }

}
