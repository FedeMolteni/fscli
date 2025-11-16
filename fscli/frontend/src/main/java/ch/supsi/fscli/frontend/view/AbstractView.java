package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.model.Handler;

import java.beans.PropertyChangeListener;

abstract public class AbstractView implements PropertyChangeListener {

    final protected Handler handler;

    protected AbstractView(Handler handler) {
        this.handler = handler;
    }

}
