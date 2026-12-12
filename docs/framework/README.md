# SDAMS application shell and plug-in guide

The window, login, dashboard layout, sidebar, top bar and shared UI kit, plus one module
per role that plugs into them. The **Instructor**, **Admin** and **Attendance Officer** modules
are complete and run inside the shell ([Attendance Officer guide](../attendance/README.md)). The other
roles show placeholder screens until their owners build them.

![Login](login.png)
![Instructor dashboard](instructor-home.png)

*(Screenshots were taken on Linux with a fallback font. On Windows the text uses Segoe UI.)*

## Run it

You need a JDK (not just a JRE), **version 17 or newer**. From the project folder:

```
./run.sh          (macOS / Linux)
run.bat           (Windows)
```

or by hand:

```
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out sdams.Main
```

**Run from the project folder.** The data files are read from `data/` next to `src/`.

IDE setup: open the folder as a Java project with `src` as the source folder, main class
`sdams.Main`, working directory = the project folder (NetBeans, IntelliJ, Eclipse and VS Code
all work the same way).

## Logging in

Log in with a staff ID or student ID and the password from `data/staff.txt` or `data/student.txt`.
The ID can be typed in any case. The person's role decides the menu.

| Role | ID | Password |
|---|---|---|
| Instructor | `I004` (Daniel Wong) | `Wong@004` |
| Admin | `A001` | `Tan@001` |
| Facilities Officer | `F014` | `Ismail@014` |
| Attendance Officer | `T020` | `Ong@020` |
| Student | `S001` | `Lim@001` |
| Manager | *none yet* | see below |

**There is no Manager in `staff.txt` yet**, so the Manager module cannot be reached. To try it, add this
line to `data/staff.txt` (on its own line at the end):

```
M001|Test Manager|Test@001|Manager|01123456780|M|null|01/01/2026|null|null
```

## How it fits together

```
LoginScreen --(ID, password)--> AuthService --> StaffRepository / StudentRepository --> User
     |
     v
MainWindow --> Session.start(user) --> ModuleRegistry.createFor(user.getRole()) --> XxxModule
     |                                                                                  |
     |                                                                      list of MenuEntry
     v                                                                                  |
ApplicationShell <---------------------------------------------------------------------+
   |         |          |
Sidebar    TopBar    ContentArea --(builds a screen on first click)--> your BasePage screens
```

1. `LoginScreen` asks `AuthService` to find the ID in `staff.txt` or `student.txt` and check the password. The result is a `User` (an `Instructor`, a `Student`, a `PlaceholderStaff`...).
2. `MainWindow` stores it in `Session`, asks `ModuleRegistry` for the module of `user.getRole()`, and hands it to the shell. The session is set **before** the module is created, so a module's constructor can read `Session.getUser()`.
3. The module lists its `MenuEntry` objects. `Sidebar` shows one item per entry; the first entry is the landing screen.
4. Clicking an item makes `ContentArea` build that entry's screen (once) and show it. `TopBar` shows the entry's label as the page title.
5. Every time a screen is shown its `onShow()` runs, so it can reload from file.
6. Logout throws away the module and all cached screens, then returns to the login screen.

If a screen throws while being built or in `onShow()`, an error panel is shown instead and the rest of the
application keeps working (the stack trace goes to the console).

**Dependency rules**

- The shell never imports a module. Only `sdams.ModuleRegistry` names the six module classes.
- A module imports `sdams.core`, `sdams.gui.common`, and the model, repository and service layers. It never imports `sdams.gui.shell`.
- Do not keep state in `static` fields of a module: a new module object is created for every login.

## Who owns what

| Package | Contents | Owner |
|---|---|---|
| `sdams` | `Main`, `ModuleRegistry` | Framework owner |
| `sdams.core` | `RoleModule`, `MenuEntry`, `Navigator`, `Session` | Framework owner |
| `sdams.gui.shell` | `MainWindow`, `ApplicationShell`, `Sidebar`, `TopBar`, `ContentArea` | Framework owner |
| `sdams.gui.login` | `LoginScreen` | Framework owner |
| `sdams.gui.common` | `Theme` and the shared kit (cheat sheet below) | Framework owner |
| `sdams.service.AuthService` | login | Framework owner |
| `sdams.tools` | `ModuleSmokeTest` | Framework owner |
| `sdams.gui.instructor` | `InstructorModule` and the five Instructor screens | Instructor owner |
| `sdams.gui.manager`, `admin`, `student`, `facilities`, `attendance` | `XxxModule` placeholder, then everything for that role | That role's owner |
| `sdams.model`, `repository`, `service`, `util`, `exception`, `data/` | one owner per file; see the root README | per file |

The five `XxxModule` placeholder files were created once by the framework owner and **now belong to the
role owners**; the framework owner will not edit them again.

## Plug in your module

1. Branch from `main` (`git checkout -b feature/<role>-<what>`).
2. Open your `XxxModule` (for example `sdams/gui/student/StudentModule.java`) and replace each placeholder entry with an entry that builds one of your screens:
   ```java
   new MenuEntry("book-classes", "Book Classes", () -> new BookClassesPage(navigator))
   ```
   The id must be unique within your module. The label appears in the sidebar and as the page title. The placeholder labels are provisional: confirm them against the assignment brief.
3. Make every screen extend `BasePage` and take colours, fonts and spacing from `Theme`. `sdams.gui.instructor` is a complete example; it also shows how to host an existing panel class (`InstructorPage`).
4. `navigator.navigateTo("some-id")` opens another entry of *your own* module (for example from a dashboard card). `Session.getUser()` tells you who is logged in; cast it to your own user class (the Instructor module does this).
5. If your role has its own `Staff` subclass (as `Instructor` does), add one `case` for it in `StaffRepository.parseLine`. Until then, people of your role are loaded as `PlaceholderStaff` and can already log in.
6. Run `java -cp out sdams.tools.ModuleSmokeTest` before opening a pull request. It builds every screen of every module.
7. Open a pull request that touches only your own package (plus the one `parseLine` case if you need it).

## Shared kit cheat sheet (`sdams.gui.common`)

| You need | Use |
|---|---|
| A screen | extend `BasePage`: `setToolbar(...)`, `setBody(...)`, override `onShow()` |
| A dashboard | `DashboardPage`: `addStatCard(caption, value)`, `setMainContent(...)` |
| A white surface | `Card`: `new Card("Title")`, or `new Card(null, 0)` for a table that touches the edges (`Theme.card()` also works) |
| A summary figure | `StatCard`: `setValue(...)`, `setHint(...)` |
| A strip above a table | `Toolbar`: `addLeft(searchField)`, `addRight(addButton)` |
| Buttons | `StyledButton.primary / secondary / ghost / danger("Text")` (same as `Theme.primaryButton`, `secondaryButton`, `dangerButton`) |
| Text inputs | `Inputs.textField(cols)`, `Inputs.passwordField(cols)`, `Inputs.setPlaceholder(field, "Search...")` |
| A labelled input with an inline error | `FormField(label, input)`: `setError("...")`, `clearError()` |
| An add/edit form in a dialog | `FormDialog` with `setSubmitHandler(...)` (return `true` to close) |
| Confirm / info / error messages | `Dialogs.confirm(...)`, `Dialogs.info(...)`, `Dialogs.error(...)` |
| A styled table | `Theme.styleTable(table)` (or `TableStyler.style`), `TableStyler.scrollPane(table)`, `TableStyler.statusRenderer()` |
| A status label | `StatusBadge("Paid")`: Paid, Present, Resolved are green; Pending, Late are amber; Absent, Overdue are red |
| A label that wraps | `new JLabel(Html.paragraph(text, widthPx))` |

Need something that is not there? Ask the framework owner. Please do not copy a private version into your module, or the screens drift apart.

![Shared kit in use](kit-example.png)

### A typical list screen

Only a pattern for using the kit. Your own data and rules go where the comments are.

```java
public class ItemsPage extends BasePage {
    private final DefaultTableModel model = new DefaultTableModel(new String[] {"ID", "Name", "Status"}, 0);

    public ItemsPage() {
        JTextField search = Inputs.textField(22);
        Inputs.setPlaceholder(search, "Search by ID or name");
        StyledButton add = StyledButton.primary("+ Add item");
        add.addActionListener(e -> openAddDialog());
        setToolbar(new Toolbar().addLeft(search).addRight(add));

        JTable table = new JTable(model);
        Theme.styleTable(table);
        table.getColumnModel().getColumn(2).setCellRenderer(TableStyler.statusRenderer());
        Card card = new Card(null, 0);
        card.setContent(TableStyler.scrollPane(table));
        setBody(card);
    }

    @Override
    public void onShow() {
        // reload the rows from YOUR repository here
    }

    private void openAddDialog() {
        JTextField name = Inputs.textField(24);
        FormField nameField = new FormField("Name", name);
        FormDialog dialog = new FormDialog(SwingUtilities.getWindowAncestor(this), "Add item", nameField, "Save");
        dialog.setSubmitHandler(() -> {
            nameField.clearError();
            if (name.getText().trim().isEmpty()) {
                nameField.setError("Enter a name.");
                return false;
            }
            // save through YOUR service here
            return true;
        });
        dialog.showDialog();
    }
}
```

## What changed in the team's code when the shell was integrated

Everything not listed here is untouched, including all Instructor screens, services, repositories,
the other model classes, `util`, `exception` and every data file.

| File | Change | Why |
|---|---|---|
| `model/User.java` | `openDashboard()` removed; abstract `getRole()` added | The shell picks the module from the role. The model no longer opens Swing windows |
| `model/Staff.java` | `@Override` on `getRole()` | now implements the abstract method |
| `model/Student.java` | `getRole()` returns `Role.STUDENT`; the "provided by the Student module" dialog removed | same |
| `model/Instructor.java` | `openDashboard()` removed | same |
| `model/enums/Role.java` | added `STUDENT` and `staffRoles()` | one role type for everyone who can log in. Use `Role.staffRoles()` for staff-only drop-downs |
| `model/PlaceholderStaff.java` | **new** | lets Manager, Admin, Facilities and Attendance staff log in until their own classes exist |
| `repository/StaffRepository.java` | builds a `PlaceholderStaff` for every non-instructor role (it used to skip them) | all staff can log in |
| `service/AuthService.java` | **new** | login against `staff.txt` and `student.txt` through `User.checkPassword` |
| `gui/common/Theme.java` | merged: **same method and constant names as before**, now charcoal and crimson | one theme. The Instructor screens now match the shell. Stock components keep the 13 px body size |
| `gui/common/LoginFrame.java` | deleted | replaced by `gui/login/LoginScreen` inside the shell |
| `gui/instructor/InstructorDashboardFrame.java` | deleted; its wiring moved to `InstructorModule` | the shell provides the window, sidebar, top bar and logout |
| `gui/instructor/InstructorHomePanel.java` | `InstructorDashboardFrame.X` became `InstructorModule.X` | the screen-id constants moved |
| `Main.java` | replaced | the real entry point |
| `InstructorModule`, `InstructorPage` | **new** | plug the five Instructor screens into the shell |

**Still placeholders from the Instructor module** (their owners replace them): the `Student`, `Booking`,
`Payment`, `Rating` model classes, their repositories, and `BookingService`. `InstructorModule` still registers
`BookingService` as the class-cancellation listener, as the Instructor README describes.

**Polymorphism for the report.** The old example `User.openDashboard()` is gone. In its place:
`User.getRole()` (each kind of user answers it differently, and the shell reacts to the answer),
`BasePanel.refresh()` (called by the shell for any screen through `InstructorPage.onShow()`), and the examples
already listed in the Instructor README (`FileRepository.parseLine()`, `SearchCriteria.matches()`, `toFileLine()`).
The class and sequence diagrams in `docs/instructor/diagrams/` still show `openDashboard()` and
`InstructorDashboardFrame` and need regenerating.

## Avoiding merge conflicts

- Edit only your own package. If you need a change elsewhere, ask the owner (an issue or a small pull request).
- One short branch per feature. Merge `main` into your branch daily. Keep pull requests small.
- The contract (`sdams.core`) is frozen. Later changes are additive only and are announced to the group.
- Do not commit IDE files or build output (`.gitignore` covers them). Turn off "reformat file on save".
- One owner per data file. Before committing, run `git status` and restore data files you did not mean to change (running the application can write to them).
- Optional: put real GitHub usernames in `.github/CODEOWNERS` and require code-owner review on `main`.

## Troubleshooting

- **"No accounts found. Run SDAMS from the project folder."** on the login screen: you started the program from the wrong folder. Run it from the folder that contains `data/` and `src/`.
- **"Couldn't read the data files."**: a data file is damaged or locked. The console shows which line failed.
- **A screen shows "This screen couldn't be opened":** that screen threw an exception. Read the stack trace in the console.
