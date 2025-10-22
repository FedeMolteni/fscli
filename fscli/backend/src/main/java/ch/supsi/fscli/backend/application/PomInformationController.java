package ch.supsi.fscli.backend.application;


import ch.supsi.fscli.backend.business.PomInformationModel;

public class PomInformationController {
    private static PomInformationController myself;

    private final PomInformationModel pomInformationModel;

    protected PomInformationController(){
        this.pomInformationModel = PomInformationModel.getInstance();
    }

    public static PomInformationController getInstance() {
        if (myself == null) {
            myself = new PomInformationController();
        }

        return myself;
    }

    public String getBackendVersion(){
        return pomInformationModel.getBackendVersion();
    }
}
