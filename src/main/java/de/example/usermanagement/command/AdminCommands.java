package de.example.usermanagement.command;

import de.example.usermanagement.security.AdminBootstrapService;
import de.example.usermanagement.user.User;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.CommandGroup;
import org.springframework.shell.core.command.annotation.Option;
import org.springframework.stereotype.Component;

@Component
@CommandGroup(prefix = "admin", name = "Administration")
public class AdminCommands {

    private final AdminBootstrapService bootstrapService;

    public AdminCommands(AdminBootstrapService bootstrapService) {
        this.bootstrapService = bootstrapService;
    }

    @Command(name = "init", description = "Einmalige Initialisierung des ersten ADMIN-Kontos")
    public String initialize(
            @Option(longName = "username", required = true) String username,
            @Option(longName = "email", required = true) String email,
            @Option(longName = "password", required = true) String password) {
        User admin = bootstrapService.initializeFirstAdmin(username, email, password);
        return "Erster ADMIN wurde angelegt: " + admin.getUsername()
                + ". Bitte jetzt mit 'auth login' anmelden.";
    }
}