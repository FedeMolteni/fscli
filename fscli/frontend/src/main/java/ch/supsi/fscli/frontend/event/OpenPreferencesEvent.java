package ch.supsi.fscli.frontend.event;

public class OpenPreferencesEvent extends AbstractEvent {
    public OpenPreferencesEvent(Object source, String propertyName, Object oldValue, Object newValue) {
        super(source, propertyName, oldValue, newValue);
    }
}
