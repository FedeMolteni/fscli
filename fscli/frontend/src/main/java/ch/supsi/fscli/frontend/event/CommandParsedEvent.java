package ch.supsi.fscli.frontend.event;

public class CommandParsedEvent extends AbstractEvent {
    public CommandParsedEvent(Object source, String propertyName, Object oldValue, Object newValue) {
        super(source, propertyName, oldValue, newValue);
    }
}
