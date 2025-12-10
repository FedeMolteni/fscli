package ch.supsi.fscli.frontend.view;

import ch.supsi.fscli.frontend.controller.EventHandler;
import ch.supsi.fscli.frontend.model.AbstractModel;

public interface ControlledView extends DataView {

    void initialize(EventHandler eventHandler, AbstractModel model);

}
