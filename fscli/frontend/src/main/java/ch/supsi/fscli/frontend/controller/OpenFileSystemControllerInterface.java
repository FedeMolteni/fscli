package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.frontend.model.AbstractModelInterface;

/**
 * Interfaccia per il controller dell'apertura di un filesystem.
 */
public interface OpenFileSystemControllerInterface {
    void handleOpen(AbstractModelInterface model);
}
