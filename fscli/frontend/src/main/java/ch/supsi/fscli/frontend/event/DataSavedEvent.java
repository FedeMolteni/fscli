package ch.supsi.fscli.frontend.event;


public class DataSavedEvent extends AbstractEvent {

    public DataSavedEvent(Object source, String propertyName, Object oldValue, Object newValue) {
        super(source,  propertyName, oldValue, newValue);
    }

}
