package ch.supsi.fscli.frontend.controller;

import javafx.scene.Node;

/**
 * Interfaccia per il controller dei font.
 */
public interface FontControllerInterface {
    void applyFont(Node node, String fontFamily, double fontSize);
    void applyFont(Node node, String viewName);
}
