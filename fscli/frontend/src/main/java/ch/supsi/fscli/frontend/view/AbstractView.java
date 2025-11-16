package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.model.AbstractModel;
import ch.supsi.fscli.frontend.model.Handler;

import java.beans.PropertyChangeListener;

abstract public class AbstractView implements PropertyChangeListener {

    final protected AbstractModel model;

    protected AbstractView(AbstractModel model) {
        this.model = model;
    }

}
