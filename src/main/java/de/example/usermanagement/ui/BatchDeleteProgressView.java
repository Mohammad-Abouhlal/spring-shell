package de.example.usermanagement.ui;

import de.example.usermanagement.user.User;
import de.example.usermanagement.user.UserService;
import org.jline.terminal.Terminal;
import org.springframework.context.annotation.Lazy;
import org.springframework.shell.jline.tui.component.view.TerminalUI;
import org.springframework.shell.jline.tui.component.view.control.AppView;
import org.springframework.shell.jline.tui.component.view.control.BoxView;
import org.springframework.shell.jline.tui.component.view.control.GridView;
import org.springframework.shell.jline.tui.component.view.control.ProgressView;
import org.springframework.shell.jline.tui.component.view.control.StatusBarView;
import org.springframework.shell.jline.tui.component.view.event.EventLoop;
import org.springframework.shell.jline.tui.component.view.event.KeyEvent;
import org.springframework.stereotype.Component;
import reactor.core.Disposable;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class BatchDeleteProgressView {

    private final Terminal terminal;

    public BatchDeleteProgressView(@Lazy Terminal terminal) {
        this.terminal = terminal;
    }

    public record BatchResult(int deleted, int failed, boolean cancelled) {
    }

    public BatchResult deleteUsers(List<Long> ids, UserService userService) {
        if (ids == null || ids.isEmpty()) {
            return new BatchResult(0, 0, false);
        }

        int total = ids.size();
        AtomicInteger processed = new AtomicInteger(0);
        AtomicInteger deleted = new AtomicInteger(0);
        AtomicInteger failed = new AtomicInteger(0);
        AtomicBoolean cancelled = new AtomicBoolean(false);
        AtomicBoolean finished = new AtomicBoolean(false);
        AtomicReference<String> currentLabel = new AtomicReference<>("Starte...");

        TerminalUI ui = new TerminalUI(terminal);
        EventLoop eventLoop = ui.getEventLoop();

        ProgressView progressView = new ProgressView(0, total);
        progressView.setTitle("Batch-Löschvorgang");
        progressView.setDescription("Vorbereitung...");
        progressView.setTickValue(0);

        BoxView detailBox = new BoxView();
        detailBox.setShowBorder(true);
        detailBox.setTitle("Status");
        detailBox.setDrawFunction((screen, rect) -> {
            var writer = screen.writerBuilder().build();
            int x = rect.x() + 1;
            int y = rect.y() + 1;
            int row = 0;

            writer.text("Aktuell: " + currentLabel.get(), x, y + row++);
            writer.text("Gelöscht: " + deleted.get() + " | Fehler: " + failed.get(), x, y + row++);
            writer.text("Fortschritt: " + processed.get() + " / " + total, x, y + row++);
            if (finished.get()) {
                writer.text("Fertig – Taste drücken (oder ESC/q) zum Schließen.", x, y + row);
            }
            return rect;
        });


        GridView centerGrid = new GridView();
        centerGrid.setRowSize(0);
        centerGrid.setColumnSize(new int[]{0});
        centerGrid.addItem(progressView, 0, 0, 1, 1, 0, 0);
        centerGrid.addItem(detailBox, 1, 0, 1, 1, 0, 0);

        // Platzhalter für den verpflichtenden menuBar-Parameter in AppView
        BoxView menuPlaceholder = new BoxView();
        menuPlaceholder.setShowBorder(false);

        StatusBarView statusBar = new StatusBarView();
        statusBar.setItems(List.of(
                StatusBarView.StatusItem.of("Batch Delete läuft"),
                StatusBarView.StatusItem.of("ESC / q: Abbrechen")
        ));

        AppView layout = new AppView(centerGrid, menuPlaceholder, statusBar);
        layout.setMenuBarVisible(false);
        layout.setStatusBarVisible(true);

        ui.configure(layout);
        ui.configure(progressView);
        ui.setRoot(layout, true);

        Disposable keySub = eventLoop.keyEvents().subscribe((KeyEvent event) -> {
            int key = event.key();
            if (key == 'q' || key == 'Q' || key == 27) {
                cancelled.set(true);
                currentLabel.set("Abbruch angefordert...");
                ui.redraw();
                terminal.raise(Terminal.Signal.INT);
            }
        });


        eventLoop.onDestroy(keySub);

        CompletableFuture<Void> worker = CompletableFuture.runAsync(() -> {
            try {
                for (Long id : ids) {
                    if (cancelled.get()) {
                        break;
                    }
                    String label = "ID " + id;
                    try {
                        User user = userService.findById(id);
                        if (user != null) {
                            label = "#" + user.getId() + " (" + user.getUsername() + ")";
                        }
                        currentLabel.set("Lösche " + label);
                        userService.delete(id);
                        deleted.incrementAndGet();
                    } catch (RuntimeException ex) {
                        failed.incrementAndGet();
                        currentLabel.set("Fehler bei " + label + ": " + ex.getMessage());
                    } finally {
                        int done = processed.incrementAndGet();
                        progressView.setDescription("Verarbeitet: " + done + " / " + total);
                        progressView.setTickValue(done);
                        ui.redraw();
                    }
                }
            } finally {
                finished.set(true);
                currentLabel.set(cancelled.get() ? "Abgebrochen." : "Fertig.");
                ui.redraw();
                terminal.raise(Terminal.Signal.INT);
            }
        });

        progressView.start();
        try {
            ui.run();
            worker.join();
        } finally {
            progressView.stop();
            keySub.dispose();
        }

        return new BatchResult(deleted.get(), failed.get(), cancelled.get());
    }
}
