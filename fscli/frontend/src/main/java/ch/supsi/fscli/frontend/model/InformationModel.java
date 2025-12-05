package ch.supsi.fscli.frontend.model;

import ch.supsi.fscli.backend.application.pom.PomInformationController;

public class InformationModel {
    private static InformationModel myself;
    private final PomInformationController pomInformationController;

    protected InformationModel() {
        pomInformationController = PomInformationController.getInstance();
    }

    public static InformationModel getInstance() {
        if (myself == null) {
            myself = new InformationModel();
        }

        return myself;
    }

    public String getBackendVersion(){
        return pomInformationController.getBackendVersion();
    }

}
