package ch.supsi.fscli.frontend.model;

import ch.supsi.fscli.frontend.observable.Observable;

public abstract class AbstractModel extends Observable {
    protected boolean changed = true;

    public boolean isChanged() {
        return changed;
    }
}
