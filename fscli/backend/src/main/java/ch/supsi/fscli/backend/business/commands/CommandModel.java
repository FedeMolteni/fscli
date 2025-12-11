package ch.supsi.fscli.backend.business.commands;

import ch.supsi.fscli.backend.application.commands.CommandBusinessInterface;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Singleton;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Singleton
public final class CommandModel implements CommandBusinessInterface {

    private final Map<String, Class<? extends ICommand>> commands;
    private final Injector injector;

    @Inject
    public CommandModel(Injector injector) {
        this.injector = injector;
        commands = new HashMap<>();

        // Commands declarations here
        commands.put("hello", HelloCommand.class);
        commands.put("mkdir", MakeDirectoryCommand.class);
        commands.put("ls", ListCommand.class);
        commands.put("pwd", PrintWorkingDirectoryCommand.class);
        commands.put("cd", ChangeDirectoryCommand.class);
        commands.put("touch", TouchCommand.class);
        commands.put("clear", ClearCommand.class);
        commands.put("help", HelpCommand.class);
        commands.put("mv", MoveCommand.class);
        commands.put("rmdir", RemoveDirectoryCommand.class);
        commands.put("rm", RemoveCommand.class);
        commands.put("ln", LnCommand.class);
    }

    @Override
    public ICommand createCommand(String alias, String[] args) {
        if (alias == null || alias.isEmpty() || commands.get(alias) == null)
            return null;

        try {
            // Usa Guice per creare l'istanza del comando con dependency injection
            ICommand cmd = injector.getInstance(commands.get(alias));
            cmd.setArgs(args);
            return cmd;
        } catch (Exception e) {
            return null;
        }
    }

    public Map<String, Class<? extends ICommand>> getCommands() {
        return Collections.unmodifiableMap(commands);
    }
}
