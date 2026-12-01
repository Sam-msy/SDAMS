package sdams.gui.instructor;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.TableRowSorter;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.gui.common.Theme;
import sdams.model.FacilityProblem;
import sdams.model.FileStorable;
import sdams.model.Instructor;
import sdams.model.enums.Priority;
import sdams.model.enums.ProblemStatus;
import sdams.service.ClassScheduleService;
import sdams.service.FacilityProblemService;
import sdams.service.criteria.ProblemSearchCriteria;
import sdams.util.DateUtil;
import sdams.util.Validator;

/**
 * "Issue Facility Problem" screen: report, view, search, update and delete
 * facility problems, and follow the Facilities Officer's progress.
 *
 * @author Su Simin (TP095292)
 */
public class FacilityProblemPanel extends BasePanel {

    private static final long serialVersionUID = 1L;

    private final transient FacilityProblemService service;
    private final FacilityProblemTableModel tableModel = new FacilityProblemTableModel();
    private final JTable tblProblems = new JTable(tableModel);
    private final JLabel lblResultCount = Theme.hint("");

    // search bar
    private final JTextField txtSearch = new JTextField(16);
    private final JComboBox<ProblemStatus> cmbFilterStatus = new JComboBox<>();
    private final JComboBox<Priority> cmbFilterPriority = new JComboBox<>();

    // form
    private final JSpinner spnLocation = new JSpinner(new SpinnerNumberModel(1,
            ClassScheduleService.MIN_CLASSROOM, ClassScheduleService.MAX_CLASSROOM, 1));
    private final JComboBox<Priority> cmbPriority = new JComboBox<>(Priority.values());
    private final JTextArea txaDescription = new JTextArea(3, 30);
    private final JLabel lblFormHint = Theme.hint("");

    private final JButton btnReport = Theme.primaryButton("Report Problem");
    private final JButton btnUpdate = Theme.secondaryButton("Save Changes");
    private final JButton btnDelete = Theme.dangerButton("Delete");
    private final JButton btnClear = Theme.secondaryButton("Clear Form");
    private final JButton btnViewDetail = Theme.secondaryButton("View Details");

    private transient FacilityProblem selected;

    public FacilityProblemPanel(Instructor instructor, FacilityProblemService service) {
        super("Facility Problems", instructor);
        this.service = service;
        setUpTable();
        setUpInputs();

        JPanel body = Theme.transparent(new JPanel(new BorderLayout(0, 12)));
        body.add(buildSearchBar(), BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(tblProblems);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        body.add(scroll, BorderLayout.CENTER);
        body.add(buildForm(), BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);

        btnReport.addActionListener(e -> perform(this::onReport));
        btnUpdate.addActionListener(e -> perform(this::onUpdate));
        btnDelete.addActionListener(e -> perform(this::onDelete));
        btnClear.addActionListener(e -> onClear());
        btnViewDetail.addActionListener(e -> onViewDetail());
        txtSearch.addActionListener(e -> perform(this::onSearch));
        cmbFilterStatus.addActionListener(e -> perform(this::onSearch));
        cmbFilterPriority.addActionListener(e -> perform(this::onSearch));
        onClear();
    }

    @Override
    public void refresh() {
        reloadTable(selected == null ? null : selected.getId());
    }

    private void onReport() throws SdamsException {
        FacilityProblem draft = readForm(FileStorable.NEW_ID);
        List<FacilityProblem> openThere = service.findOpenProblemsAt(draft.getLocation());
        if (!openThere.isEmpty()) {
            StringBuilder message = new StringBuilder("Room " + draft.getLocation() + " already has "
                    + openThere.size() + " unresolved problem(s):\n");
            for (FacilityProblem p : openThere) {
                message.append("  - ").append(p.getId()).append(' ').append(shorten(p.getDescription()))
                        .append(" (").append(p.getStatus()).append(", recorded ")
                        .append(DateUtil.format(p.getRecordedDate())).append(")\n");
            }
            message.append("\nIs this a different problem? Choose Yes to report it.");
            if (!confirm(message.toString())) {
                return;
            }
        }
        FacilityProblem saved = service.reportProblem(instructor, draft);
        showSuccess("Problem " + saved.getId() + " was reported. The Facilities Officer will follow it up.");
        reloadTable(saved.getId());
    }

    private void onUpdate() throws SdamsException {
        if (!requireSelection()) {
            return;
        }
        String id = selected.getId();
        service.updateProblem(instructor, readForm(id));
        showSuccess("Problem " + id + " was updated.");
        reloadTable(id);
    }

    private void onDelete() throws SdamsException {
        if (!requireSelection()) {
            return;
        }
        if (!confirm("Delete problem " + selected.getId() + " (Room " + selected.getLocation() + ": "
                + shorten(selected.getDescription()) + ")?\nThis cannot be undone.")) {
            return;
        }
        String id = selected.getId();
        service.deleteProblem(instructor, id);
        showSuccess("Problem " + id + " was deleted.");
        selected = null;
        reloadTable(null);
    }

    private void onClear() {
        tblProblems.clearSelection();
        selected = null;
        spnLocation.setValue(1);
        cmbPriority.setSelectedItem(Priority.MEDIUM);
        txaDescription.setText("");
        setFormEditable(true);
        lblFormHint.setText("Describe a new problem, or select one in the table to see or change it.");
        updateButtons();
    }

    private void onSearch() throws SdamsException {
        ProblemSearchCriteria criteria = new ProblemSearchCriteria();
        criteria.setKeyword(txtSearch.getText());
        criteria.setStatus((ProblemStatus) cmbFilterStatus.getSelectedItem());
        criteria.setPriority((Priority) cmbFilterPriority.getSelectedItem());
        List<FacilityProblem> results = service.search(instructor.getId(), criteria);
        tableModel.setRows(results);
        long open = results.stream().filter(FacilityProblem::isOpen).count();
        lblResultCount.setText(results.size() + " problem(s), " + open + " not resolved");
        if (selected != null && !reselect(selected.getId())) {
            onClear();
        }
    }

    private void onResetSearch() throws SdamsException {
        txtSearch.setText("");
        cmbFilterStatus.setSelectedIndex(0);
        cmbFilterPriority.setSelectedIndex(0);
        onSearch();
    }

    private void onViewDetail() {
        if (requireSelection()) {
            new ProblemDetailDialog(owner(), selected).setVisible(true);
        }
    }

    private void fillForm(FacilityProblem problem) {
        spnLocation.setValue(problem.getLocation());
        cmbPriority.setSelectedItem(problem.getPriority());
        txaDescription.setText(problem.getDescription());
        txaDescription.setCaretPosition(0);
        boolean editable = problem.isEditableBy(instructor.getId());
        setFormEditable(editable);
        lblFormHint.setText(editable ? "Editing " + problem.getId() + " (open)"
                : problem.getId() + " is " + problem.getStatus().getDisplayName().toLowerCase()
                        + " and can no longer be changed. Use View Details to follow it.");
    }

    private FacilityProblem readForm(String id) throws ValidationException {
        commitSpinner(spnLocation, "location", "Classroom number");
        int location = (Integer) spnLocation.getValue();
        Priority priority = Validator.requireSelection("priority", "priority", (Priority) cmbPriority.getSelectedItem());
        String description = Validator.requireText("description", "Description", txaDescription.getText(),
                FacilityProblemService.DESCRIPTION_MAX_LENGTH);
        Validator.requireMinLength("description", "Description", description,
                FacilityProblemService.DESCRIPTION_MIN_LENGTH);
        return new FacilityProblem(id, description, instructor.getId(), priority, location);
    }

    private void reloadTable(String selectId) {
        perform(this::onSearch);
        if (selectId == null || !reselect(selectId)) {
            onClear();
        }
    }

    private boolean reselect(String problemId) {
        int modelRow = tableModel.findRow(p -> p.getId().equals(problemId));
        int viewRow = modelRow < 0 ? -1 : tblProblems.convertRowIndexToView(modelRow);
        if (viewRow < 0) {
            return false;
        }
        tblProblems.setRowSelectionInterval(viewRow, viewRow);
        tblProblems.scrollRectToVisible(tblProblems.getCellRect(viewRow, 0, true));
        return true;
    }

    private void onRowSelected() {
        int viewRow = tblProblems.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        selected = tableModel.getRowAt(tblProblems.convertRowIndexToModel(viewRow));
        fillForm(selected);
        updateButtons();
    }

    private void updateButtons() {
        boolean editable = selected != null && selected.isEditableBy(instructor.getId());
        btnReport.setEnabled(selected == null);
        btnUpdate.setEnabled(editable);
        btnDelete.setEnabled(editable);
        btnViewDetail.setEnabled(selected != null);
    }

    private void setFormEditable(boolean editable) {
        spnLocation.setEnabled(editable);
        cmbPriority.setEnabled(editable);
        txaDescription.setEditable(editable);
        txaDescription.setBackground(editable ? Theme.SURFACE : Theme.BACKGROUND);
    }

    private boolean requireSelection() {
        if (selected == null) {
            showWarning("Please select a problem in the table first.");
            return false;
        }
        return true;
    }

    private static String shorten(String text) {
        return text.length() <= 60 ? text : text.substring(0, 57) + "...";
    }

    private void setUpTable() {
        Theme.styleTable(tblProblems);
        StatusCellRenderer statusRenderer = new StatusCellRenderer();
        tblProblems.setDefaultRenderer(ProblemStatus.class, statusRenderer);
        tblProblems.setDefaultRenderer(Priority.class, statusRenderer);
        tblProblems.setRowSorter(new TableRowSorter<>(tableModel));
        Theme.setColumnWidths(tblProblems, 70, 60, 380, 80, 100, 100, 100);
        tblProblems.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onRowSelected();
            }
        });
        tblProblems.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && selected != null) {
                    onViewDetail();
                }
            }
        });
        tblProblems.setToolTipText("Double-click a problem to see all details");
    }

    private void setUpInputs() {
        cmbFilterStatus.addItem(null);
        for (ProblemStatus s : ProblemStatus.values()) {
            cmbFilterStatus.addItem(s);
        }
        cmbFilterStatus.setRenderer(Theme.allOptionRenderer("All statuses"));
        cmbFilterPriority.addItem(null);
        for (Priority p : Priority.values()) {
            cmbFilterPriority.addItem(p);
        }
        cmbFilterPriority.setRenderer(Theme.allOptionRenderer("All priorities"));
        txaDescription.setLineWrap(true);
        txaDescription.setWrapStyleWord(true);
        txtSearch.setToolTipText("Search by ID, description, status, priority, room (e.g. \"room 3\") or date");
        registerField("location", spnLocation);
        registerField("priority", cmbPriority);
        registerField("description", txaDescription);
    }

    private JPanel buildSearchBar() {
        JPanel bar = Theme.transparent(new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)));
        JButton btnSearch = Theme.primaryButton("Search");
        JButton btnReset = Theme.secondaryButton("Reset");
        btnSearch.addActionListener(e -> perform(this::onSearch));
        btnReset.addActionListener(e -> perform(this::onResetSearch));
        bar.add(new JLabel("Search"));
        bar.add(txtSearch);
        bar.add(cmbFilterStatus);
        bar.add(cmbFilterPriority);
        bar.add(btnSearch);
        bar.add(btnReset);
        bar.add(lblResultCount);
        return bar;
    }

    private JPanel buildForm() {
        JPanel form = Theme.card();
        form.setLayout(new BorderLayout(0, 8));
        JPanel header = Theme.transparent(new JPanel(new BorderLayout()));
        header.add(Theme.heading("Problem Details"), BorderLayout.WEST);
        header.add(lblFormHint, BorderLayout.EAST);
        form.add(header, BorderLayout.NORTH);

        JPanel grid = Theme.transparent(new JPanel(new GridBagLayout()));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 8);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.gridx = 0;
        c.gridy = 0;
        grid.add(new JLabel("Classroom *"), c);
        c.gridx = 1;
        c.weightx = 0.2;
        grid.add(spnLocation, c);
        c.gridx = 2;
        c.weightx = 0;
        grid.add(new JLabel("Description *"), c);
        c.gridx = 3;
        c.weightx = 1;
        c.gridheight = 3;
        c.fill = GridBagConstraints.BOTH;
        grid.add(new JScrollPane(txaDescription), c);
        c.gridheight = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridy = 1;
        c.gridx = 0;
        c.weightx = 0;
        grid.add(new JLabel("Priority *"), c);
        c.gridx = 1;
        c.weightx = 0.2;
        grid.add(cmbPriority, c);
        c.gridy = 2;
        c.gridx = 2;
        c.weightx = 0;
        grid.add(Theme.hint(FacilityProblemService.DESCRIPTION_MIN_LENGTH + "-"
                + FacilityProblemService.DESCRIPTION_MAX_LENGTH + " chars"), c);
        form.add(grid, BorderLayout.CENTER);

        JPanel buttons = Theme.transparent(new JPanel(new BorderLayout()));
        JPanel main = Theme.transparent(new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)));
        main.add(btnReport);
        main.add(btnUpdate);
        main.add(btnDelete);
        main.add(btnClear);
        JPanel extra = Theme.transparent(new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)));
        extra.add(Theme.hint("Only open problems you reported can be changed."));
        extra.add(btnViewDetail);
        buttons.add(main, BorderLayout.WEST);
        buttons.add(extra, BorderLayout.EAST);
        form.add(buttons, BorderLayout.SOUTH);
        return form;
    }
}
