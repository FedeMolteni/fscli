package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.frontend.model.AbstractModelInterface;

public interface QuitInterface extends EventHandler {
    void handleQuit(AbstractModelInterface model);
}