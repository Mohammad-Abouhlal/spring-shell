package de.example.usermanagement.command;

import de.example.usermanagement.security.SessionService;
import de.example.usermanagement.ui.TuiLabSupport;
import de.example.usermanagement.ui.UserViewsCatalog;
import de.example.usermanagement.user.UserService;
import org.springframework.shell.core.command.annotation.Argument;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.CommandGroup;
import org.springframework.stereotype.Component;

@Component
@CommandGroup(prefix = "tui", name = "Terminal UI Demos")
public class TuiDemoCommands {

    private final TuiLabSupport labSupport;
    private final UserViewsCatalog viewsCatalog;
    private final UserService userService;
    private final SessionService sessionService;

    public TuiDemoCommands(
            TuiLabSupport labSupport,
            UserViewsCatalog viewsCatalog,
            UserService userService,
            SessionService sessionService) {
        this.labSupport = labSupport;
        this.viewsCatalog = viewsCatalog;
        this.userService = userService;
        this.sessionService = sessionService;
    }

    @Command(name = "demo", description = "Startet ein TUI-Lernbeispiel (intro, events, app, box, button, dialog, grid, input, list, menu, menubar, progress, statusbar)")
    public String demo(@Argument(index = 0, defaultValue = "app") String name) {
        return switch (name.toLowerCase()) {
            case "intro" -> labSupport.runIntroduction(userService.findAll().size());
            case "events" -> labSupport.runEventsLab(sessionService);
            case "app" -> viewsCatalog.runAppViewDemo(userService, sessionService);
            case "box" -> viewsCatalog.runBoxViewDemo(sessionService);
            case "button" -> viewsCatalog.runButtonViewDemo();
            case "dialog" -> viewsCatalog.runDialogViewDemo();
            case "grid" -> viewsCatalog.runGridViewDemo(userService);
            case "input" -> viewsCatalog.runInputViewDemo();
            case "list" -> viewsCatalog.runListViewDemo(userService);
            case "menu" -> viewsCatalog.runMenuViewDemo();
            case "menubar" -> viewsCatalog.runMenuBarViewDemo();
            case "progress" -> viewsCatalog.runProgressViewDemo(userService);
            case "statusbar" -> viewsCatalog.runStatusBarViewDemo(sessionService);
            default -> "Unbekanntes Demo: " + name;
        };
    }
}
