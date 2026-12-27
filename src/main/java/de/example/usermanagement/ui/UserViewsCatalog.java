package de.example.usermanagement.ui;

import de.example.usermanagement.security.SessionService;
import de.example.usermanagement.user.User;
import de.example.usermanagement.user.UserService;
import org.jline.terminal.Terminal;
import org.springframework.context.annotation.Lazy;
import org.springframework.shell.jline.tui.component.view.TerminalUI;
import org.springframework.shell.jline.tui.component.view.control.AppView;
import org.springframework.shell.jline.tui.component.view.control.BoxView;
import org.springframework.shell.jline.tui.component.view.control.ButtonView;
import org.springframework.shell.jline.tui.component.view.control.DialogView;
import org.springframework.shell.jline.tui.component.view.control.GridView;
import org.springframework.shell.jline.tui.component.view.control.InputView;
import org.springframework.shell.jline.tui.component.view.control.ListView;
import org.springframework.shell.jline.tui.component.view.control.MenuBarView;
import org.springframework.shell.jline.tui.component.view.control.MenuView;
import org.springframework.shell.jline.tui.component.view.control.ProgressView;
import org.springframework.shell.jline.tui.component.view.control.StatusBarView;
import org.springframework.shell.jline.tui.component.view.control.View;
import org.springframework.shell.jline.tui.component.view.event.EventLoop;
import org.springframework.shell.jline.tui.component.view.event.KeyEvent;
import org.springframework.stereotype.Component;
import reactor.core.Disposable;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class UserViewsCatalog {

    private final Terminal terminal;

    public UserViewsCatalog(@Lazy Terminal terminal) {
        this.terminal = terminal;
    }

    private void runSingle(View view) {
        TerminalUI ui = new TerminalUI(terminal);
        EventLoop eventLoop = ui.getEventLoop();

        ui.configure(view);
        ui.setRoot(view, true);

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
    }

    /** AppView: Gesamtlayout mit MenuBar, Content und StatusBar */
    public String runAppViewDemo(UserService users, SessionService session) {
        View main = buildUserSummaryBox(users);
        MenuBarView menuBar = buildMenuBar();
        StatusBarView statusBar = buildStatusBar(session);

        AppView app = new AppView(main, menuBar, statusBar);
        app.setTitle("UserManagement AppView (q = Quit)");
        runSingle(app);
        return "AppView beendet.";
    }

    /** BoxView: Rahmen, Titel & eigene drawFunction */
    public String runBoxViewDemo(SessionService session) {
        String info = formatSessionInfo(session);

        BoxView box = new BoxView();
        box.setTitle("Session Box (q = Quit)");
        box.setShowBorder(true);
        box.setDrawFunction((screen, rect) -> {
            var writer = screen.writerBuilder().build();
            if (rect.height() > 1) {
                writer.text("Session: " + info, rect.x() + 1, rect.y() + 1);
            }
            return rect;
        });
        runSingle(box);
        return "BoxView beendet.";
    }

    /** ButtonView: Interaktive Aktion (z. B. Reset/Refresh) */
    public String runButtonViewDemo() {
        AtomicReference<String> state = new AtomicReference<>("Bereit (Cache nicht geleert)");
        String buttonLabel = "Benutzer-Cache neu laden";
        ButtonView button = new ButtonView(buttonLabel);
        button.setTitle("ButtonView Demo (q = Quit)");
        // Je nach Spring-Shell-Version: setOnClick(...) oder EventLoop-Key/Mouse-Handler nutzen
        BoxView wrapper = new BoxView();
        wrapper.setTitle("ButtonView Demo (q = Quit)");
        wrapper.setShowBorder(true);
        wrapper.setDrawFunction((screen, rect) -> {
            var writer = screen.writerBuilder().build();
            if (rect.height() > 1) {
                writer.text("Button: " + buttonLabel, rect.x() + 1, rect.y() + 1);

            }
            if (rect.height() > 2) {
                writer.text("Status: " + state.get(), rect.x() + 1, rect.y() + 2);
            }
            return rect;
        });

        TerminalUI ui = new TerminalUI(terminal);
        EventLoop eventLoop = ui.getEventLoop();
        ui.configure(button);
        ui.configure(wrapper);
        ui.setRoot(wrapper, true);

        Disposable keySub = eventLoop.keyEvents().subscribe((KeyEvent event) -> {
            int key = event.key();
            if (key == '\r' || key == '\n' || key == KeyEvent.Key.Enter) {
                state.set("Neu geladen (OK)");
                ui.redraw();
            } else if (key == 'q' || key == 'Q' || key == 27) {
                terminal.raise(Terminal.Signal.INT);
            }
        });
        eventLoop.onDestroy(keySub);

        try {
            ui.run();
        } finally {
            keySub.dispose();
        }
        return "ButtonView beendet.";
    }

    /** DialogView: Modal-/Bestätigungsdialog */
    public String runDialogViewDemo() {
        BoxView content = new BoxView();
        content.setTitle("Benutzer löschen? (q = Quit)");
        content.setShowBorder(true);
        content.setDrawFunction((screen, rect) -> {
            var writer = screen.writerBuilder().build();
            if (rect.height() > 1) {
                writer.text("Soll der ausgewählte Benutzer wirklich gelöscht werden?", rect.x() + 1, rect.y() + 1);
            }
            if (rect.height() > 2) {
                writer.text("[q / ESC] Schließen", rect.x() + 1, rect.y() + 2);
            }
            return rect;
        });

        DialogView dialog = new DialogView();

        TerminalUI ui = new TerminalUI(terminal);
        EventLoop eventLoop = ui.getEventLoop();

        ui.configure(content);
        ui.configure(dialog);
        ui.setRoot(content, true);
        ui.setModal(dialog);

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
        return "DialogView beendet.";
    }

    /** GridView: Mehrspaltiges Raster-Layout für Kennzahlen/Karten */
    public String runGridViewDemo(UserService users) {
        List<User> all = users.findAll();
        long active = all.stream().filter(User::isEnabled).count();

        BoxView totalCard = new BoxView();
        totalCard.setTitle("Gesamt");
        totalCard.setShowBorder(true);
        totalCard.setDrawFunction((s, r) -> {
            if (r.height() > 1) {
                s.writerBuilder().build().text(String.valueOf(all.size()), r.x() + 1, r.y() + 1);
            }
            return r;
        });

        BoxView activeCard = new BoxView();
        activeCard.setTitle("Aktiv");
        activeCard.setShowBorder(true);
        activeCard.setDrawFunction((s, r) -> {
            if (r.height() > 1) {
                s.writerBuilder().build().text(String.valueOf(active), r.x() + 1, r.y() + 1);
            }
            return r;
        });

        GridView grid = new GridView();
        grid.setRowSize(0);
        grid.setColumnSize(0, 0);
        grid.addItem(totalCard, 0, 0, 1, 1, 0, 0);
        grid.addItem(activeCard, 0, 1, 1, 1, 0, 0);
        runSingle(grid);
        return "GridView beendet.";
    }

    /** InputView: Texteingabe (z. B. Suchbegriff für user search) */
    public String runInputViewDemo() {
        InputView input = new InputView();
        input.setTitle("Suche (q = Quit)");
        input.setShowBorder(true);
        runSingle(input);
        return "InputView beendet.";
    }

    /** ListView: Auswahlliste aller Benutzer */
    public String runListViewDemo(UserService users) {
        List<String> items = users.findAll().stream()
                .map(u -> "#" + u.getId() + " " + u.getUsername() + " (" + u.getRole() + ")")
                .toList();

        ListView listView = new ListView();
        listView.setTitle("Benutzerliste (q = Quit)");
        listView.setItems(items);
        runSingle(listView);
        return "ListView beendet.";
    }

    /** MenuView: Kontext-/Aktionsmenü für UserCommands */
    public String runMenuViewDemo() {
        MenuView menu = new MenuView(List.of(
                MenuView.MenuItem.of("user list", MenuView.MenuItemCheckStyle.NOCHECK, () -> {}),
                MenuView.MenuItem.of("user create", MenuView.MenuItemCheckStyle.NOCHECK, () -> {}),
                MenuView.MenuItem.of("auth whoami", MenuView.MenuItemCheckStyle.NOCHECK, () -> {})
        ));
        menu.setTitle("Aktionen (q = Quit)");
        runSingle(menu);
        return "MenuView beendet.";
    }

    /** MenuBarView: Obere Menüleiste */
    public String runMenuBarViewDemo() {
        MenuBarView menuBar = buildMenuBar();
        runSingle(menuBar);
        return "MenuBarView beendet.";
    }

    /** ProgressView: Fortschrittsanzeige (z. B. Anteil aktiver Konten) */
    public String runProgressViewDemo(UserService users) {
        List<User> all = users.findAll();
        long active = all.stream().filter(User::isEnabled).count();
        int percent = all.isEmpty() ? 0 : (int) Math.round((active * 100.0) / all.size());

        ProgressView progress = new ProgressView(0, 100);
        progress.setTitle("Aktive Benutzerquote (q = Quit)");
        progress.setDescription(active + " von " + all.size() + " aktiv");
        progress.setTickValue(percent);

        TerminalUI ui = new TerminalUI(terminal);
        EventLoop eventLoop = ui.getEventLoop();
        ui.configure(progress);
        ui.setRoot(progress, true);

        Disposable keySub = eventLoop.keyEvents().subscribe((KeyEvent event) -> {
            int key = event.key();
            if (key == 'q' || key == 'Q' || key == 27) {
                terminal.raise(Terminal.Signal.INT);
            }
        });
        eventLoop.onDestroy(keySub);

        progress.start();
        try {
            ui.run();
        } finally {
            progress.stop();
            keySub.dispose();
        }
        return "ProgressView beendet.";
    }

    /** StatusBarView: Untere Statuszeile mit Session-Info */
    public String runStatusBarViewDemo(SessionService session) {
        StatusBarView statusBar = buildStatusBar(session);
        runSingle(statusBar);
        return "StatusBarView beendet.";
    }

    private MenuBarView buildMenuBar() {
        MenuBarView.MenuBarItem adminMenu = MenuBarView.MenuBarItem.of(
                "Admin",
                MenuView.MenuItem.of("admin init")
        );
        MenuBarView.MenuBarItem authMenu = MenuBarView.MenuBarItem.of(
                "Auth",
                MenuView.MenuItem.of("auth login"),
                MenuView.MenuItem.of("auth whoami"),
                MenuView.MenuItem.of("auth logout")
        );
        MenuBarView.MenuBarItem usersMenu = MenuBarView.MenuBarItem.of(
                "Users",
                MenuView.MenuItem.of("user list"),
                MenuView.MenuItem.of("user create")
        );
        return MenuBarView.of(adminMenu, authMenu, usersMenu);
    }

    private StatusBarView buildStatusBar(SessionService session) {
        StatusBarView bar = new StatusBarView();
        String userText = "User: " + formatSessionInfo(session);
        bar.setItems(List.of(
                StatusBarView.StatusItem.of(userText),
                StatusBarView.StatusItem.of("F10: Menü"),
                StatusBarView.StatusItem.of("q: Beenden")
        ));
        return bar;
    }

    private BoxView buildUserSummaryBox(UserService users) {
        List<User> all = users.findAll();
        BoxView box = new BoxView();
        box.setTitle("Benutzer");
        box.setShowBorder(true);
        box.setDrawFunction((screen, rect) -> {
            var writer = screen.writerBuilder().build();
            int y = rect.y() + 1;
            int maxRows = Math.max(0, rect.height() - 1);
            for (int i = 0; i < all.size() && i < maxRows; i++) {
                User u = all.get(i);
                writer.text("#" + u.getId() + " " + u.getUsername() + " [" + u.getRole() + "]", rect.x() + 1, y + i);
            }
            return rect;
        });
        return box;
    }

    private String formatSessionInfo(SessionService session) {
        try {
            User current = session.requireUser();
            return current.getUsername() + " [" + current.getRole() + "]";
        } catch (RuntimeException ex) {
            return "Nicht angemeldet";
        }
    }
}
