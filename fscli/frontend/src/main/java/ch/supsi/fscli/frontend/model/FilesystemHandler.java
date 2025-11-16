package ch.supsi.fscli.frontend.model;

public interface FilesystemHandler extends Handler {
    void parseCommand();
    void interpretCommand();
    void executeCommand();
}
