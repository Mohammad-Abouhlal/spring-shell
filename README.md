# User Management CLI

Terminal-only user management application built with **Java 25**, **Spring Boot 4.2.1**, **Spring Shell 4.0.4**, **Spring Data JPA**, **Flyway**, **MySQL 8.4**, and **Spring Shell Terminal UI (TUI)** (`org.springframework.shell.jline.tui`).

No REST controllers or web frontends are included; all workflows run directly inside the interactive JLine terminal.

## Features

* **Authentication & Session Management:** Single-process in-memory CLI session (`SessionService`) with BCrypt password hashing and service-layer role enforcement.
* **User Administration:** Create, list, inspect, search, update, enable/disable, change passwords, change roles, and delete users.
* **Interactive TUI Demos & Dialogs:** Terminal UI components (`TerminalUI`, `EventLoop`, `BoxView`, `DialogView`, `ProgressView`, `MenuBarView`, `StatusBarView`, `GridView`, `InputView`, `ListView`) triggered via `tui demo` and integrated into confirmation/progress flows.
* **Schema Migrations:** Versioned MySQL schema management via Flyway.

## Prerequisites

* **Java 25**
* **Maven 3.9+** (or Maven Wrapper)
* **Docker / Docker Compose** (for MySQL 8.4)

## Quick Start

1. **Start MySQL 8.4**

   ```bash
   docker compose up -d
   ```

2. **Run tests & package**

   ```bash
   mvn clean test
   ```

3. **Start the CLI**

   ```bash
   mvn spring-boot:run
   ```

4. **Explore commands**

   ```text
   shell:> help
   ```

### Database Configuration

Defaults live in `src/main/resources/application.yml`. Override them with environment variables when needed:

| Variable | Purpose |
| :--- | :--- |
| `DB_URL` | JDBC connection URL for MySQL 8.4 |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |

## First Start & Bootstrap

After MySQL is up and the shell is running, initialize the first administrator once:

```text
admin init --username admin --email admin@example.org --password <12+-chars>
auth login --username admin --password <same-password>
```

* `admin init` refuses to run once an active `ADMIN` account already exists.
* Passwords are BCrypt-hashed prior to persistence.

## Commands

### Authentication & Bootstrap

```text
admin init --username admin --email admin@example.org --password <12+-chars>
auth login --username admin --password <password>
auth whoami
auth logout
```

### User Management

```text
user create --username alice --email alice@example.org --password <12+-chars> --role USER
user list
user get --id 1
user search alice
user update --id 1 --email alice.new@example.org --first-name Alice --last-name Example
user change-password --id 1 --new-password <12+-chars>
user change-role --id 1 --role MANAGER
user disable --id 1
user enable --id 1
user delete --id 1
```

### Terminal UI Demos

```text
tui demo
```

Available demo modes include `intro`, `events`, `app`, `box`, `button`, `dialog`, `grid`, `input`, `list`, `menu`, `menubar`, `progress`, and `statusbar`.

## Architecture & TUI Notes

* **Security & Session:** `SessionService` holds an in-memory session for the active CLI process; authorization checks are enforced in the application service layer.
* **Password Handling:** Passing `--password` on the command line is intended for demos and local development only, as arguments can end up in shell history or process listings. Prefer JLine hidden/masked prompting before any production rollout.
* **TUI & Terminal Caveats:** `TerminalUI` views use `EventLoop` subscriptions and `Screen` drawing tailored to Spring Shell 4.0.4. In some terminals or IDE consoles, `ESC` may be buffered or consumed by escape-sequence handling—use `q` / `Q` or `n` / `N` as reliable exit/cancel keys alongside `Enter`.
* **Testing Scope:** Current unit tests focus on authentication and session behavior; integration tests, command availability checks, completion providers, and richer table/dialog coverage are planned next.