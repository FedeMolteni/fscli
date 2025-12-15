package ch.supsi.fscli.frontend.controller;

import javafx.scene.Parent;

/**
 * Interfaccia per il loader delle view FXML.
 */
public interface FxmlViewLoaderInterface {
    Parent load(Object controller, String fxmlPath);
}
