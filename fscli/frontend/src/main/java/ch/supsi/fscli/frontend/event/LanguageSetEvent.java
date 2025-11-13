package ch.supsi.fscli.frontend.event;


public class LanguageSetEvent extends AbstractEvent {

    public LanguageSetEvent(Object source, String propertyName, Object oldValue, Object newValue) {
        super(source, propertyName, oldValue, newValue);
    }

}
