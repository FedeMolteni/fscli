package ch.supsi.fscli.frontend.observable;

import ch.supsi.fscli.frontend.event.AbstractEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

abstract public class Observable {

    private final Map<Class<? extends AbstractEvent>, List<PropertyChangeListener>> observers = new HashMap<>();

    protected PropertyChangeSupport pcs;

    public Observable() {
        this.pcs = new PropertyChangeSupport(this);
    }

    public List<PropertyChangeListener> getPropertyChangeListeners() {
        return List.of(this.pcs.getPropertyChangeListeners());
    }

    public void firePropertyChange(PropertyChangeEvent event) {
        // there must be a valid event to proceed
        if (event == null) {
            return;
        }

        // the event is forwarded only if old and new values differ
        Object oldValue = event.getOldValue();
        Object newValue = event.getNewValue();
        if (oldValue == null || newValue == null || !oldValue.equals(newValue)) {
            String name = event.getPropertyName();

            List<PropertyChangeListener> listeners = observers.get(event.getClass());
            if (listeners != null) {
                // sequential single-threaded version
                // listeners.forEach(listener -> listener.propertyChange(event));

                // parallel multi-threaded version
                listeners.parallelStream().forEach(listener -> listener.propertyChange(event));
            }
        }
    }

    public void addPropertyChangeListener(PropertyChangeListener pcl, Class<? extends AbstractEvent> eventClass) {
        // minimal checks
        if (pcs != null && eventClass != null) {
            observers.computeIfAbsent(eventClass, k -> new ArrayList<>()).add(pcl);
        }
    }

    public void removePropertyChangeListener(PropertyChangeListener pcl, Class<? extends AbstractEvent> eventClass) {
        if (observers.containsKey(eventClass)) {
            observers.get(eventClass).remove(pcl);
        }
    }

}
