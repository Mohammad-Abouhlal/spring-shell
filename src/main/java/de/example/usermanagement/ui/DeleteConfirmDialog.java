package de.example.usermanagement.ui;

import org.jline.terminal.Terminal;
import org.springframework.context.annotation.Lazy;
import org.springframework.shell.jline.tui.component.view.TerminalUI;
import org.springframework.shell.jline.tui.component.view.control.BoxView;
import org.springframework.shell.jline.tui.component.view.event.EventLoop;
import org.springframework.shell.jline.tui.component.view.event.KeyEvent;
import org.springframework.stereotype.Component;
import reactor.core.Disposable;

import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class DeleteConfirmDialog {

    private final Terminal terminal;

    public DeleteConfirmDialog(@Lazy Terminal terminal) {
        this.terminal = terminal;
    }

    public boolean confirm(long userId, String username) {
        AtomicBoolean confirmed = new AtomicBoolean(false);

        TerminalUI ui = new TerminalUI(terminal);
        EventLoop eventLoop = ui.getEventLoop();

        BoxView dialogBox = new BoxView();
        dialogBox.setTitle("Benutzer löschen");
        dialogBox.setShowBorder(true);
        dialogBox.setDrawFunction((screen, rect) -> {
            var writer = screen.writerBuilder().build();
            int x = rect.x() + 1;
            int y = rect.y() + 1;

            if (rect.height() > 1) {
                writer.text("ID: " + userId + " (" + username + ")", x, y);
            }
            if (rect.height() > 2) {
                writer.text("[Enter] Löschen bestätigen   [ESC / q] Abbrechen", x, y + 1);
            }
            return rect;
        });

        ui.configure(dialogBox);
        ui.setRoot(dialogBox, true);

        Disposable keySub = eventLoop.keyEvents().subscribe((KeyEvent event) -> {
            int key = event.key();
            if (key == '\r' || key == '\n' || key == KeyEvent.Key.Enter) {
                confirmed.set(true);
                terminal.raise(Terminal.Signal.INT);
            } else if (key == 27 || key == 'q' || key == 'Q' || key == 'n' || key == 'N') {
                confirmed.set(false);
                terminal.raise(Terminal.Signal.INT);
            }
        });
        eventLoop.onDestroy(keySub);

        try {
            ui.run();
        } finally {
            keySub.dispose();
        }

        return confirmed.get();
    }
}
