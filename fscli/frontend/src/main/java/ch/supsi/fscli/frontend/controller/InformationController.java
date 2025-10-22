package ch.supsi.fscli.frontend.controller;


import ch.supsi.fscli.backend.application.PomInformationController;
import ch.supsi.fscli.frontend.model.InformationModel;

public class InformationController {
    private static InformationController myself;
    private final InformationModel informationModel;

    protected InformationController(){
        informationModel = InformationModel.getInstance();
    }

    public static InformationController getInstance() {
        if (myself == null) {
            myself = new InformationController();
        }

        return myself;
    }

    public String getBackendVersion(){
        return informationModel.getBackendVersion();
    }
}
