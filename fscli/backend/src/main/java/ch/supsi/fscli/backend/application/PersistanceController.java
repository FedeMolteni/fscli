package ch.supsi.fscli.backend.application;

import ch.supsi.fscli.backend.business.PreferencesModel;

public class PersistanceController implements PersistanceBusinessInterface {
    private static PersistanceController myself;

    private final PreferencesBusinessInterface preferencesModel;

    protected PersistanceController() {
        this.preferencesModel = PreferencesModel.getInstance();
    }

    public static PersistanceController getInstance() {
        if (myself == null) {
            myself = new PersistanceController();
        }
        return myself;
    }
}
