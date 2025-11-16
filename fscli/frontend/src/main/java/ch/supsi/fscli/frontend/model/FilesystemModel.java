package ch.supsi.fscli.frontend.model;

public class FilesystemModel extends AbstractModel{
    protected static FilesystemModel model;

    protected FilesystemModel() {
        super();
        this.changed = false;
    }

    //singleton
    public static FilesystemModel getInstance() {
        if (model == null) {
            model = new FilesystemModel();
        }
        return model;
    }

    
}
