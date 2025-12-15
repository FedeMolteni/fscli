package ch.supsi.fscli.frontend.controller;


import ch.supsi.fscli.frontend.model.InformationModel;
import com.google.inject.Inject;
import com.google.inject.Singleton;

@Singleton
public class InformationController implements InformationControllerInterface {
    private final InformationModel informationModel;

    @Inject
    public InformationController(InformationModel informationModel){
        this.informationModel = informationModel;
    }

    @Override
    public String getBackendVersion(){
        return informationModel.getBackendVersion();
    }
}
