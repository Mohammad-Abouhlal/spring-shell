package de.example.usermanagement.command;
import de.example.usermanagement.ui.DeleteConfirmDialog;
import de.example.usermanagement.user.*;
import org.jline.reader.EndOfFileException;
import org.jline.reader.LineReader;
import org.jline.reader.UserInterruptException;
import org.springframework.context.annotation.Lazy;
import org.springframework.shell.core.command.annotation.*;
import org.springframework.shell.jline.tui.table.*;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Locale;

@Component
@CommandGroup(prefix="user",name="User Management")
public class UserCommands {

  private final LineReader lineReader;
  private final UserService service;
  private final DeleteConfirmDialog deleteConfirmDialog;

  public UserCommands(
          @Lazy LineReader lineReader,
          UserService service,
          @Lazy DeleteConfirmDialog deleteConfirmDialog) {
    this.lineReader = lineReader;
    this.service = service;
    this.deleteConfirmDialog = deleteConfirmDialog;
  }


  @Command(name="create",description="Benutzer anlegen")
  public String create(@Option(longName="username",required=true) String username,
    @Option(longName="email",required=true) String email,
    @Option(longName="password",required=true) String password,
    @Option(longName="role",defaultValue="USER") Role role,
    @Option(longName="first-name") String first,@Option(longName="last-name") String last,
    @Option(longName="address") String address,@Option(longName="phone") String phone){
    User u=service.create(username,email,password,role,first,last,address,phone);
    return "Erstellt: #"+u.getId()+" "+u.getUsername();
  }

  @Command(name = "list", description = "Alle Benutzer auflisten")
  public String list() {

    List<User> users = service.findAll();

    if (users.isEmpty()) {
      throw new IllegalStateException("Keine Benutzer vorhanden.");
    }

    TableModelBuilder modelBuilder = new TableModelBuilder();

    modelBuilder.addRow()
            .addValue("ID")
            .addValue("USERNAME")
            .addValue("EMAIL")
            .addValue("ROLE")
            .addValue("ACTIVE");

    for (User user : users) {
      modelBuilder.addRow()
              .addValue(user.getId())
              .addValue(user.getUsername())
              .addValue(user.getEmail())
              .addValue(user.getRole())
              .addValue(user.isEnabled());
    }

    TableModel model = modelBuilder.build();

    Table table = new TableBuilder(model)
            .addFullBorder(BorderStyle.fancy_light)
            .build();

    return table.render(120);
  }

  @Command(name="get",description="Benutzer per ID anzeigen")
  public String get(@Argument(index=0) long id){return format(service.findById(id));}

  @Command(name="search",description="Nach Username oder E-Mail suchen")
  public String search(@Argument(index=0) String term){
    return service.search(term).stream().map(this::format).reduce((a,b)->a+"\\n"+b).orElse("Keine Treffer.");
  }

  @Command(name="update",description="Benutzerprofil aktualisieren")
  public String update(@Option(longName="id",required=true) long id,
    @Option(longName="email",required=true) String email,
    @Option(longName="first-name") String first,@Option(longName="last-name") String last,
    @Option(longName="address") String address,@Option(longName="phone") String phone){
    return "Aktualisiert: "+service.update(id,email,first,last,address,phone).getUsername();
  }

  @Command(name = "delete", description = "Benutzer löschen")
  public String delete(
          @Option(longName = "id", required = true) long id,
          @Option(longName = "tui", defaultValue = "false") boolean useTui) {

    boolean confirmed = useTui
            ? confirmDeleteWithTui(id)
            : confirmDelete(id);

    if (!confirmed) {
      return "Löschen abgebrochen.";
    }

    service.delete(id);
    return "Gelöscht: " + id;
  }

  private boolean confirmDeleteWithTui(long id) {
    String username = service.findById(id).getUsername();
    return deleteConfirmDialog.confirm(id, username);
  }

  private boolean confirmDelete(long id) {
    String prompt = "Benutzer mit ID " + id + " wirklich löschen? [j/N]: ";
    while (true) {
      try {
        String answer = lineReader.readLine(prompt);
        if (answer == null) {
          return false;
        }
        String normalized = answer.trim().toLowerCase(Locale.ROOT);
        if (normalized.equals("j") || normalized.equals("ja") || normalized.equals("y") || normalized.equals("yes")) {
          return true;
        }
        if (normalized.isEmpty() || normalized.equals("n") || normalized.equals("nein") || normalized.equals("no")) {
          return false;
        }
        lineReader.getTerminal().writer().println("Bitte 'j' (ja) oder 'n' (nein) eingeben.");
        lineReader.getTerminal().flush();
      } catch (UserInterruptException | EndOfFileException e) {
        return false;
      }
    }
  }

  @Command(name="change-role",description="Benutzerrolle ändern")
  public String role(@Option(longName="id",required=true) long id,@Option(longName="role",required=true) Role role){
    return "Neue Rolle: "+service.changeRole(id,role).getRole();
  }

  @Command(name="change-password",description="Passwort ändern")
  public String password(@Option(longName="id",required=true) long id,
    @Option(longName="new-password",required=true) String password){
    service.changePassword(id,password);return "Passwort geändert.";
  }

  @Command(name="enable",description="Benutzer aktivieren")
  public String enable(@Option(longName="id",required=true) long id){service.setEnabled(id,true);return "Aktiviert.";}

  @Command(name="disable",description="Benutzer deaktivieren")
  public String disable(@Option(longName="id",required=true) long id){service.setEnabled(id,false);return "Deaktiviert.";}
  private String format(User u){
    return "ID: "+u.getId()+"\\nUsername: "+u.getUsername()+"\\nE-Mail: "+u.getEmail()
      +"\\nRole: "+u.getRole()+"\\nName: "+n(u.getFirstName())+" "+n(u.getLastName())
      +"\\nAdresse: "+n(u.getAddress())+"\\nTelefon: "+n(u.getPhoneNumber())
      +"\\nAktiv: "+u.isEnabled();
  }
  private String n(String s){return s==null||s.isBlank()?"-":s;}
}