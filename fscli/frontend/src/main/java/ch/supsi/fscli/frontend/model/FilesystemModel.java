package ch.supsi.fscli.frontend.model;

import ch.supsi.fscli.frontend.event.CommandParsedEvent;
import ch.supsi.fscli.frontend.event.DataSavedEvent;

import java.io.Serializable;

public class FilesystemModel extends AbstractModel implements FilesystemHandler {
    protected static FilesystemModel model;
    private int numberOfExecutions;

    protected FilesystemModel() {
        super();
        this.changed = false;
        this.numberOfExecutions = 0;
    }

    //singleton
    public static FilesystemModel getInstance() {
        if (model == null) {
            model = new FilesystemModel();
        }
        return model;
    }

    @Override
    public void parseCommand() {
        // do something
        // ...
        int oldNumberOfExecutions = this.numberOfExecutions;
        this.numberOfExecutions++;

        firePropertyChange(new CommandParsedEvent(this, "numberOfExecutions", oldNumberOfExecutions, numberOfExecutions));
    }

    @Override
    public void interpretCommand() {
        // do something
        // ...
    }

    @Override
    public void executeCommand() {
        // do something
        // ...
    }
}
