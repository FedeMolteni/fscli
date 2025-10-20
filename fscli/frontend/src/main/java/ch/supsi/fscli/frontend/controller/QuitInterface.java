package ch.supsi.fscli.frontend.controller;

import ch.supsi.fscli.frontend.model.AbstractModel;

public interface QuitInterface extends EventHandler {
    void handleQuit(AbstractModel model);
}