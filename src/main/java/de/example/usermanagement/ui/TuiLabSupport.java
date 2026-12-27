package de.example.usermanagement.ui;

import de.example.usermanagement.security.SessionService;
import de.example.usermanagement.user.User;
import org.jline.terminal.Terminal;
import org.springframework.context.annotation.Lazy;
import org.springframework.shell.jline.tui.component.view.TerminalUI;
import org.springframework.shell.jline.tui.component.view.control.BoxView;
import org.springframework.shell.jline.tui.component.view.event.EventLoop;
import org.springframework.shell.jline.tui.component.view.event.KeyEvent;
import org.springframework.shell.jline.tui.component.view.event.MouseEvent;
import org.springframework.stereotype.Component;
import reactor.core.Disposable;

@Component
public class TuiLabSupport {

    private final Terminal terminal;

    public TuiLabSupport(@Lazy Terminal terminal) {
        this.terminal = terminal;
    }

    /** 1. Introduction: Minimaler TerminalUI-Start mit Root-View */
    public String runIntroduction(int userCount) {
        TerminalUI ui = new TerminalUI(terminal);
        EventLoop eventLoop = ui.getEventLoop();

        BoxView root = new BoxView();
        root.setTitle("UserManagement TUI Intro (q = Quit)");
        root.setShowBorder(true);
        root.setDrawFunction((screen, rect) -> {
            var writer = screen.writerBuilder().build();
            int x = rect.x() + 1;
            int y = rect.y() + 1;
            if (rect.height() > 1) {
                writer.text("Aktive Benutzer im System: " + userCount, x, y);
            }
            if (rect.height() > 2) {
                writer.text("Drücke q oder ESC zum Beenden.", x, y + 1);
            }
            return rect;
        });

        ui.configure(root);
        ui.setRoot(root, true);

        Disposable keySub = eventLoop.keyEvents().subscribe((KeyEvent event) -> {
            int key = event.key();
            if (key == 'q' || key == 'Q' || key == 27) {
                terminal.raise(Terminal.Signal.INT);
            }
        });
        eventLoop.onDestroy(keySub);

        try {
            ui.run();
        } finally {
            keySub.dispose();
        }
        return "Introduction-TUI beendet.";
    }

    private String resolveActor(SessionService sessionService) {
        try {
            User current = sessionService.requireUser();
            return current.getUsername(); // ggf. auf getName() / getEmail() anpassen, falls getUsername() nicht existiert
        } catch (RuntimeException ex) {
            return "anonymous";
        }
    }


    /** 2. Events: EventLoop, KeyEvent & MouseEvent abonnieren */
    public String runEventsLab(SessionService sessionService) {
        TerminalUI ui = new TerminalUI(terminal);
        EventLoop eventLoop = ui.getEventLoop();

        String actor = resolveActor(sessionService);

        BoxView view = new BoxView();
        view.setTitle("Events Lab (q = Quit)");
        view.setShowBorder(true);

        final String[] lastEvent = {"Warte auf Tastatur- oder Maus-Events..."};

        view.setDrawFunction((screen, rect) -> {
            var writer = screen.writerBuilder().build();
            int x = rect.x() + 1;
            int y = rect.y() + 1;
            if (rect.height() > 1) {
                writer.text("Benutzer: " + actor, x, y);
            }
            if (rect.height() > 2) {
                writer.text(lastEvent[0], x, y + 1);
            }
            return rect;
        });

        ui.configure(view);
        ui.setRoot(view, true);

        // Tastatur-Events (z. B. Hotkey 'q' / ESC zum Schließen)
        Disposable keySub = eventLoop.keyEvents().subscribe((KeyEvent event) -> {
            int key = event.key();
            lastEvent[0] = "KeyEvent: code=" + key;
            if (key == 'q' || key == 'Q' || key == 27) {
                terminal.raise(Terminal.Signal.INT);
            } else {
                ui.redraw();
            }
        });

        // Maus-Events (Koordinaten auswerten)
        Disposable mouseSub = eventLoop.mouseEvents().subscribe((MouseEvent event) -> {
            lastEvent[0] = "Click @ " + event.x() + "," + event.y() + " (" + actor + ")";
            view.setTitle("Events Lab - " + lastEvent[0]);
            ui.redraw();
        });

        eventLoop.onDestroy(keySub);
        eventLoop.onDestroy(mouseSub);

        try {
            ui.run();
        } finally {
            keySub.dispose();
            mouseSub.dispose();
        }
        return "Events-Lab beendet.";
    }
}
