package ch.supsi.fscli.frontend.model;

public abstract class AbstractModel {
    // questo flag viene cambiato dal controller ogni volta che avviene una modifica al filesystem
    private boolean hasUnsavedChanges = true;

    public boolean hasUnsavedChanges() {
        return hasUnsavedChanges;
    }

    public void setHasUnsavedChanges(boolean hasUnsavedChanges) {
        this.hasUnsavedChanges = hasUnsavedChanges;
    }
}
