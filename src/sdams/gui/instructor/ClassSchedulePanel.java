package sdams.gui.instructor;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.TableRowSorter;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.gui.common.Theme;
import sdams.model.ClassSession;
import sdams.model.FacilityProblem;
import sdams.model.FileStorable;
import sdams.model.Instructor;
import sdams.model.Student;
import sdams.model.enums.Discipline;
import sdams.model.enums.SessionPhase;
import sdams.service.ClassScheduleService;
import sdams.service.InstructorReportService;
import sdams.service.criteria.ClassSearchCriteria;
import sdams.util.DataFormat;
import sdams.util.DateUtil;
import sdams.util.Validator;

/**
 * "Manage Class Schedule" screen: add, view, search, update and cancel
 * classes, plus a weekly calendar, weekly classes, duplicates, class rosters
 * and export.
 *
 * @author Su Simin (TP095292)
 */
public class ClassSchedulePanel extends BasePanel {

    private static final long serialVersionUID = 1L;
    private static final String LIST_VIEW = "list";
    private static final String CALENDAR_VIEW = "calendar";

    private final transient ClassScheduleService service;
    private final transient InstructorReportService reportService;
    private final ClassSessionTableModel tableModel = new ClassSessionTableModel();
    private final WeeklyCalendarPanel calendar = new WeeklyCalendarPanel();
    private final JTable tblClasses = new JTable(tableModel);
    private final CardLayout viewLayout = new CardLayout();
    private final JPanel viewCards = new JPanel(viewLayout);
    private final JLabel lblWeek = Theme.heading("");
    private final JLabel lblResultCount = Theme.hint("");
    private boolean showingCalendar;

    // search bar
    private final JTextField txtSearch = new JTextField(16);
    private final JComboBox<SessionPhase> cmbFilterPhase = new JComboBox<>();
    private final JButton btnToggleView = Theme.secondaryButton("Calendar View");

    // form
    private final JComboBox<Discipline> cmbTitle = new JComboBox<>();
    private final JSpinner spnDate = new JSpinner(new SpinnerDateModel());
    private final JSpinner spnTime = new JSpinner(new SpinnerDateModel());
    private final JLabel lblEndTime = Theme.hint("");
    private final JSpinner spnClassroom = new JSpinner(new SpinnerNumberModel(1,
            ClassScheduleService.MIN_CLASSROOM, ClassScheduleService.MAX_CLASSROOM, 1));
    private final JSpinner spnCapacity = new JSpinner(new SpinnerNumberModel(20,
            ClassScheduleService.MIN_CAPACITY, ClassScheduleService.MAX_CAPACITY, 1));
    private final JTextField txtPrice = new JTextField();
    private final JLabel lblFormHint = Theme.hint("");

    // actions
    private final JButton btnAdd = Theme.primaryButton("Add Class");
    private final JButton btnUpdate = Theme.secondaryButton("Save Changes");
    private final JButton btnCancelClass = Theme.dangerButton("Cancel Class");
    private final JButton btnClear = Theme.secondaryButton("Clear Form");
    private final JButton btnDuplicate = Theme.secondaryButton("Duplicate...");
    private final JButton btnRecurring = Theme.secondaryButton("Repeat Weekly...");
    private final JButton btnViewRoster = Theme.secondaryButton("View Roster");
    private final JButton btnExport = Theme.secondaryButton("Export");

    private transient ClassSession selected;

    public ClassSchedulePanel(Instructor instructor, ClassScheduleService service,
            InstructorReportService reportService) {
        super("Manage Class Schedule", instructor);
        this.service = service;
        this.reportService = reportService;
        setUpTable();
        setUpInputs();

        JPanel body = Theme.transparent(new JPanel(new BorderLayout(0, 12)));
        body.add(buildSearchBar(), BorderLayout.NORTH);
        viewCards.setOpaque(false);
        JScrollPane tableScroll = new JScrollPane(tblClasses);
        tableScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        viewCards.add(tableScroll, LIST_VIEW);
        viewCards.add(buildCalendarView(), CALENDAR_VIEW);
        body.add(viewCards, BorderLayout.CENTER);
        body.add(buildForm(), BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);

        wireActions();
        onClear();
    }

    @Override
    public void refresh() {
        reloadTable(selected == null ? null : selected.getId());
    }

    // ------------------------------------------------------------------ actions

    private void onAdd() throws SdamsException {
        ClassSession draft = readForm(FileStorable.NEW_ID);
        service.checkSession(instructor, draft);
        if (!confirmClassroomProblems(draft.getClassroomNumber())) {
            return;
        }
        ClassSession saved = service.createSession(instructor, draft);
        showSuccess("Class " + saved.getId() + " (" + saved.getTitle() + ") was added for "
                + saved.getDate().format(DateUtil.DISPLAY_DATE) + ", " + saved.getTimeRange()
                + ", Room " + saved.getClassroomNumber() + ".");
        reloadTable(saved.getId());
    }

    private void onUpdate() throws SdamsException {
        if (!requireSelection()) {
            return;
        }
        ClassSession changed = readForm(selected.getId());
        service.checkSession(instructor, changed);
        if (changed.getClassroomNumber() != selected.getClassroomNumber()
                && !confirmClassroomProblems(changed.getClassroomNumber())) {
            return;
        }
        service.updateSession(instructor, changed);
        showSuccess("Class " + changed.getId() + " was updated.");
        reloadTable(changed.getId());
    }

    private void onCancelClass() throws SdamsException {
        if (!requireSelection()) {
            return;
        }
        if (!confirm("Cancel " + selected.getId() + " " + selected.getTitle() + " on "
                + selected.getDate().format(DateUtil.DISPLAY_DATE) + ", " + selected.getTimeRange()
                + "?\n\n" + selected.getBookedSeat() + " booked seat(s): their bookings will be cancelled"
                + " and paid bookings refunded.\nThis cannot be undone.")) {
            return;
        }
        String id = selected.getId();
        int cancelledBookings = service.cancelSession(instructor, id);
        showSuccess("Class " + id + " was cancelled.\n" + cancelledBookings
                + " booking(s) were cancelled and refunded.");
        reloadTable(id);
    }

    private void onClear() {
        tblClasses.clearSelection();
        selected = null;
        cmbTitle.setSelectedItem(instructor.getSpecialization());
        spnDate.setValue(DateUtil.toDate(LocalDate.now().plusDays(1)));
        spnTime.setValue(DateUtil.toDate(LocalTime.of(18, 0)));
        spnClassroom.setValue(1);
        spnCapacity.setValue(20);
        txtPrice.setText("");
        updateEndTime();
        lblFormHint.setText("Fill in the form to add a new class, or select a class in the table to edit it.");
        updateButtons();
    }

    private void onSearch() throws SdamsException {
        ClassSearchCriteria criteria = new ClassSearchCriteria();
        criteria.setKeyword(txtSearch.getText());
        criteria.setPhase((SessionPhase) cmbFilterPhase.getSelectedItem());
        List<ClassSession> results = service.search(instructor.getId(), criteria);
        tableModel.setRows(results);
        lblResultCount.setText(results.size() + " class(es)");
        if (selected != null && !reselect(selected.getId())) {
            onClear();
        }
    }

    private void onResetSearch() throws SdamsException {
        txtSearch.setText("");
        cmbFilterPhase.setSelectedIndex(0);
        onSearch();
    }

    private void onDuplicate() throws SdamsException {
        if (!requireSelection()) {
            return;
        }
        LocalDate suggested = selected.getDate().plusWeeks(1);
        if (!suggested.isAfter(LocalDate.now())) {
            suggested = LocalDate.now().plusDays(1);
        }
        JSpinner spnNewDate = dateSpinner();
        spnNewDate.setValue(DateUtil.toDate(suggested));
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(new JLabel("<html>Copy <b>" + selected.getTitle() + "</b> (" + selected.getTimeRange()
                + ", Room " + selected.getClassroomNumber() + ") to a new date:</html>"), BorderLayout.NORTH);
        panel.add(spnNewDate, BorderLayout.CENTER);
        if (JOptionPane.showConfirmDialog(this, panel, "Duplicate Class", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        commitSpinner(spnNewDate, "date", "Date");
        ClassSession copy = service.duplicateSession(instructor, selected.getId(),
                DateUtil.toLocalDate((Date) spnNewDate.getValue()));
        showSuccess("Class copied as " + copy.getId() + " on " + copy.getDate().format(DateUtil.DISPLAY_DATE) + ".");
        reloadTable(copy.getId());
    }

    private void onRecurring() throws SdamsException {
        ClassSession template = readForm(FileStorable.NEW_ID);
        if (!confirmClassroomProblems(template.getClassroomNumber())) {
            return;
        }
        int weeks = new RecurringSessionDialog(owner(), template).showDialog();
        if (weeks == 0) {
            return;
        }
        List<ClassSession> created = service.createRecurringSessions(instructor, template, weeks);
        ClassSession first = created.get(0);
        ClassSession last = created.get(created.size() - 1);
        showSuccess(created.size() + " weekly classes were created (" + first.getId() + " to " + last.getId()
                + "), from " + first.getDate().format(DateUtil.DISPLAY_DATE) + " to "
                + last.getDate().format(DateUtil.DISPLAY_DATE) + ".");
        reloadTable(first.getId());
    }

    private void onViewRoster() {
        if (!requireSelection()) {
            return;
        }
        List<Student> students = service.getRoster(selected.getId());
        new ClassRosterDialog(owner(), selected, students).setVisible(true);
    }

    private void onExport() throws SdamsException {
        Path target = chooseExportFile("class_schedule_" + instructor.getId() + ".txt");
        if (target != null) {
            reportService.exportSchedule(instructor, target);
            showSuccess("The schedule was exported to:\n" + target.toAbsolutePath());
        }
    }

    private void toggleCalendarView() {
        showingCalendar = !showingCalendar;
        viewLayout.show(viewCards, showingCalendar ? CALENDAR_VIEW : LIST_VIEW);
        btnToggleView.setText(showingCalendar ? "List View" : "Calendar View");
        if (showingCalendar) {
            loadCalendar();
        }
    }

    // ------------------------------------------------------------------ form

    private void fillForm(ClassSession session) {
        cmbTitle.setSelectedItem(session.getTitle());
        spnDate.setValue(DateUtil.toDate(session.getDate()));
        spnTime.setValue(DateUtil.toDate(session.getTime()));
        spnClassroom.setValue(session.getClassroomNumber());
        spnCapacity.setValue(session.getCapacity());
        txtPrice.setText(DataFormat.formatMoney(session.getPrice()));
        updateEndTime();
        if (session.isEditable()) {
            lblFormHint.setText("Editing " + session.getId() + "  |  " + session.getBookedSeat() + " of "
                    + session.getCapacity() + " seats booked");
        } else {
            lblFormHint.setText(session.getId() + " is " + session.getPhase().getDisplayName().toLowerCase()
                    + " and can no longer be edited. You can duplicate it.");
        }
    }

    private ClassSession readForm(String id) throws ValidationException {
        Discipline title = Validator.requireSelection("title", "class", (Discipline) cmbTitle.getSelectedItem());
        commitSpinner(spnDate, "date", "Date");
        commitSpinner(spnTime, "time", "Time");
        commitSpinner(spnClassroom, "classroom", "Classroom number");
        commitSpinner(spnCapacity, "capacity", "Capacity");
        LocalDate date = DateUtil.toLocalDate((Date) spnDate.getValue());
        LocalTime time = DateUtil.toLocalTime((Date) spnTime.getValue());
        int classroom = (Integer) spnClassroom.getValue();
        int capacity = (Integer) spnCapacity.getValue();
        double price = Validator.parseMoney("price", "Price", txtPrice.getText(), ClassScheduleService.MIN_PRICE,
                ClassScheduleService.MAX_PRICE);
        return new ClassSession(id, title, instructor.getId(), date, time, price, capacity, classroom);
    }

    private void updateEndTime() {
        LocalTime start = DateUtil.toLocalTime((Date) spnTime.getValue());
        lblEndTime.setText("ends " + DateUtil.format(start.plusMinutes(ClassSession.DURATION_MINUTES))
                + " (" + ClassSession.DURATION_MINUTES + " min)");
    }

    // ------------------------------------------------------------------ helpers

    private void reloadTable(String selectId) {
        perform(this::onSearch);
        if (selectId == null || !reselect(selectId)) {
            onClear();
        }
        if (showingCalendar) {
            loadCalendar();
        }
    }

    /**
     * Selects the row of a class if it is visible in the table.
     *
     * @return false if the class is not in the current results
     */
    private boolean reselect(String classId) {
        int modelRow = tableModel.findRow(s -> s.getId().equals(classId));
        int viewRow = modelRow < 0 ? -1 : tblClasses.convertRowIndexToView(modelRow);
        if (viewRow < 0) {
            return false;
        }
        tblClasses.setRowSelectionInterval(viewRow, viewRow);
        tblClasses.scrollRectToVisible(tblClasses.getCellRect(viewRow, 0, true));
        return true;
    }

    private void loadCalendar() {
        LocalDate start = calendar.getWeekStart();
        calendar.setWeek(start, service.getWeekSchedule(instructor.getId(), start));
        calendar.scrollToFirstSession();
        lblWeek.setText(start.format(DateUtil.SHORT_DATE) + " - " + start.plusDays(6).format(DateUtil.SHORT_DATE)
                + " " + start.plusDays(6).getYear());
    }

    private void onRowSelected() {
        int viewRow = tblClasses.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        selected = tableModel.getRowAt(tblClasses.convertRowIndexToModel(viewRow));
        fillForm(selected);
        updateButtons();
    }

    private void onCalendarClick(ClassSession session) {
        selected = session;
        fillForm(session);
        updateButtons();
    }

    private void updateButtons() {
        boolean hasSelection = selected != null;
        boolean editable = hasSelection && selected.isEditable();
        btnUpdate.setEnabled(editable);
        btnCancelClass.setEnabled(editable);
        btnDuplicate.setEnabled(hasSelection);
        btnViewRoster.setEnabled(hasSelection);
    }

    private boolean requireSelection() {
        if (selected == null) {
            showWarning("Please select a class in the table first.");
            return false;
        }
        return true;
    }

    /**
     * Warns about unresolved facility problems in a classroom before using it.
     *
     * @return true to continue
     */
    private boolean confirmClassroomProblems(int classroom) {
        List<FacilityProblem> problems = service.getOpenProblemsInClassroom(classroom);
        if (problems.isEmpty()) {
            return true;
        }
        StringBuilder message = new StringBuilder("Room " + classroom + " has " + problems.size()
                + " unresolved facility problem(s):\n");
        for (FacilityProblem problem : problems) {
            message.append("  - ").append(problem.getId()).append(' ').append(problem.getDescription())
                    .append(" (").append(problem.getPriority()).append(" priority, ")
                    .append(problem.getStatus()).append(")\n");
        }
        message.append("\nDo you still want to use this classroom?");
        return confirm(message.toString());
    }

    private JSpinner dateSpinner() {
        JSpinner spinner = new JSpinner(new SpinnerDateModel());
        spinner.setEditor(new JSpinner.DateEditor(spinner, DateUtil.DATE_PATTERN));
        return spinner;
    }

    private void setUpTable() {
        Theme.styleTable(tblClasses);
        tblClasses.setDefaultRenderer(SessionPhase.class, new StatusCellRenderer());
        tblClasses.setRowSorter(new TableRowSorter<>(tableModel));
        Theme.setColumnWidths(tblClasses, ClassSessionTableModel.COLUMN_WIDTHS);
        tblClasses.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onRowSelected();
            }
        });
    }

    private void setUpInputs() {
        for (Discipline d : Discipline.values()) {
            cmbTitle.addItem(d);
        }
        cmbTitle.setToolTipText("You can only schedule classes of your specialization ("
                + instructor.getSpecialization() + ")");
        spnDate.setEditor(new JSpinner.DateEditor(spnDate, DateUtil.DATE_PATTERN));
        spnTime.setEditor(new JSpinner.DateEditor(spnTime, "HH:mm"));
        spnTime.addChangeListener(e -> updateEndTime());

        cmbFilterPhase.addItem(null);
        for (SessionPhase p : SessionPhase.values()) {
            cmbFilterPhase.addItem(p);
        }
        cmbFilterPhase.setRenderer(Theme.allOptionRenderer("All statuses"));
        txtSearch.setToolTipText("Search by ID, class, room (e.g. \"room 3\"), date or time");

        registerField("title", cmbTitle);
        registerField("date", spnDate);
        registerField("time", spnTime);
        registerField("classroom", spnClassroom);
        registerField("capacity", spnCapacity);
        registerField("price", txtPrice);
        btnRecurring.setToolTipText("Uses the form as the first class and repeats it every week");
        btnDuplicate.setToolTipText("Copies the selected class to another date");
    }

    private void wireActions() {
        btnAdd.addActionListener(e -> perform(this::onAdd));
        btnUpdate.addActionListener(e -> perform(this::onUpdate));
        btnCancelClass.addActionListener(e -> perform(this::onCancelClass));
        btnClear.addActionListener(e -> onClear());
        btnDuplicate.addActionListener(e -> perform(this::onDuplicate));
        btnRecurring.addActionListener(e -> perform(this::onRecurring));
        btnViewRoster.addActionListener(e -> perform(this::onViewRoster));
        btnExport.addActionListener(e -> perform(this::onExport));
        btnToggleView.addActionListener(e -> toggleCalendarView());
        txtSearch.addActionListener(e -> perform(this::onSearch));
        cmbFilterPhase.addActionListener(e -> perform(this::onSearch));
        calendar.setSessionClickListener(this::onCalendarClick);
    }

    private JPanel buildSearchBar() {
        JPanel bar = Theme.transparent(new JPanel(new BorderLayout()));
        JPanel left = Theme.transparent(new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)));
        JButton btnSearch = Theme.primaryButton("Search");
        JButton btnReset = Theme.secondaryButton("Reset");
        btnSearch.addActionListener(e -> perform(this::onSearch));
        btnReset.addActionListener(e -> perform(this::onResetSearch));
        left.add(new JLabel("Search"));
        left.add(txtSearch);
        left.add(cmbFilterPhase);
        left.add(btnSearch);
        left.add(btnReset);
        left.add(lblResultCount);
        JPanel right = Theme.transparent(new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)));
        right.add(btnToggleView);
        right.add(btnExport);
        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildCalendarView() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Theme.SURFACE);
        panel.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        JPanel nav = Theme.transparent(new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6)));
        JButton btnPrevious = Theme.secondaryButton("< Previous");
        JButton btnThisWeek = Theme.secondaryButton("This Week");
        JButton btnNext = Theme.secondaryButton("Next >");
        btnPrevious.addActionListener(e -> {
            calendar.previousWeek();
            loadCalendar();
        });
        btnNext.addActionListener(e -> {
            calendar.nextWeek();
            loadCalendar();
        });
        btnThisWeek.addActionListener(e -> {
            calendar.setWeek(DateUtil.startOfWeek(LocalDate.now()), Map.of());
            loadCalendar();
        });
        nav.add(btnPrevious);
        nav.add(btnThisWeek);
        nav.add(btnNext);
        nav.add(lblWeek);
        nav.add(Theme.hint("   Click a class to load it into the form."));
        panel.add(nav, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(calendar);
        scroll.setColumnHeaderView(calendar.createDayHeader());
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildForm() {
        JPanel form = Theme.card();
        form.setLayout(new BorderLayout(0, 8));
        JPanel header = Theme.transparent(new JPanel(new BorderLayout()));
        header.add(Theme.heading("Class Details"), BorderLayout.WEST);
        header.add(lblFormHint, BorderLayout.EAST);
        form.add(header, BorderLayout.NORTH);

        JPanel grid = Theme.transparent(new JPanel(new GridBagLayout()));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 8);
        c.fill = GridBagConstraints.HORIZONTAL;
        addField(grid, c, 0, 0, "Class *", cmbTitle);
        addField(grid, c, 0, 2, "Date *", spnDate);
        JPanel timeBox = Theme.transparent(new JPanel(new BorderLayout(8, 0)));
        timeBox.add(spnTime, BorderLayout.CENTER);
        timeBox.add(lblEndTime, BorderLayout.EAST);
        addField(grid, c, 0, 4, "Start time *", timeBox);
        addField(grid, c, 1, 0, "Classroom *", spnClassroom);
        addField(grid, c, 1, 2, "Capacity *", spnCapacity);
        addField(grid, c, 1, 4, "Price (RM) *", txtPrice);
        form.add(grid, BorderLayout.CENTER);

        JPanel buttons = Theme.transparent(new JPanel(new BorderLayout()));
        JPanel main = Theme.transparent(new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)));
        main.add(btnAdd);
        main.add(btnUpdate);
        main.add(btnCancelClass);
        main.add(btnClear);
        JPanel extra = Theme.transparent(new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)));
        extra.add(btnRecurring);
        extra.add(btnDuplicate);
        extra.add(btnViewRoster);
        buttons.add(main, BorderLayout.WEST);
        buttons.add(extra, BorderLayout.EAST);
        form.add(buttons, BorderLayout.SOUTH);
        return form;
    }

    private static void addField(JPanel grid, GridBagConstraints c, int row, int column, String label,
            JComponent field) {
        c.gridy = row;
        c.gridx = column;
        c.weightx = 0;
        grid.add(new JLabel(label), c);
        c.gridx = column + 1;
        c.weightx = 1;
        grid.add(field, c);
    }
}
