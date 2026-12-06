package gym.ui;

import gym.model.Member;
import gym.model.MembershipPlan;
import gym.model.PlanRegistry;
import gym.model.Role;
import gym.service.AttendanceService;
import gym.service.DateUtil;
import gym.service.MemberInput;
import gym.service.MemberService;
import gym.service.ValidationException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Presentation layer for the Members module: input form, action buttons and records table.
 * It never validates or stores anything itself - it passes text to MemberService and shows the outcome.
 */
class MemberPanel extends JPanel {

    private static final String[] COLUMNS =
            {"ID", "Name", "Email", "Phone", "Date of Birth", "Plan", "Joined", "Expires", "Status", "Fee (PKR)"};
    private static final int STATUS_COLUMN = 8;
    private static final Color GREEN = new Color(0x1B7F3B);
    private static final Color RED = new Color(0xB00020);

    private final MemberService memberService;
    private final AttendanceService attendanceService;
    private final PlanRegistry plans;
    private final Runnable onAttendanceChanged;

    private final JTextField nameField = new JTextField(14);
    private final JTextField emailField = new JTextField(16);
    private final JTextField phoneField = new JTextField(14);
    private final JTextField dobField = new JTextField(DateUtil.PATTERN_HINT.length());
    private final JTextField joinDateField = new JTextField(DateUtil.PATTERN_HINT.length());
    private final JComboBox<String> planBox = new JComboBox<>();
    private final JLabel feeLabel = new JLabel();
    private final JTextField searchField = new JTextField(22);
    private final JLabel statusLabel = new JLabel(" ");

    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private List<Member> shownMembers = List.of(); // same order as the table rows

    private final JButton addButton = new JButton("Add Member");
    private final JButton updateButton = new JButton("Update Selected");
    private final JButton deleteButton = new JButton("Delete Selected");
    private final JButton clearButton = new JButton("Clear Form");
    private final JButton checkInButton = new JButton("Check In");

    MemberPanel(Role role, MemberService memberService, AttendanceService attendanceService,
                PlanRegistry plans, Runnable onAttendanceChanged) {
        super(new BorderLayout(10, 10));
        this.memberService = memberService;
        this.attendanceService = attendanceService;
        this.plans = plans;
        this.onAttendanceChanged = onAttendanceChanged;

        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(buildFormPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        wireActions();
        applyRolePermissions(role);
        clearForm();
        refreshTable();
    }

    // ------------------------------------------------------------------ layout

    /** Input form: three columns of label+field pairs, with the action buttons underneath. */
    private JPanel buildFormPanel() {
        for (MembershipPlan plan : plans.all()) {
            planBox.addItem(plan.getName());
        }
        dobField.setToolTipText("Format: " + DateUtil.PATTERN_HINT);
        joinDateField.setToolTipText("Format: " + DateUtil.PATTERN_HINT);

        JPanel planRow = new JPanel(new BorderLayout(10, 0));
        planRow.add(planBox, BorderLayout.CENTER);
        planRow.add(feeLabel, BorderLayout.EAST);

        JPanel fields = new JPanel(new GridBagLayout());
        FormUtil.addField(fields, 0, 0, "Full name:", nameField);
        FormUtil.addField(fields, 0, 1, "Email:", emailField);
        FormUtil.addField(fields, 0, 2, "Phone:", phoneField);
        FormUtil.addField(fields, 1, 0, "Date of birth (" + DateUtil.PATTERN_HINT + "):", dobField);
        FormUtil.addField(fields, 1, 1, "Join date (" + DateUtil.PATTERN_HINT + "):", joinDateField);
        FormUtil.addField(fields, 1, 2, "Membership plan:", planRow);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);
        buttons.add(checkInButton);

        JPanel form = new JPanel(new BorderLayout(0, 4));
        form.setBorder(BorderFactory.createTitledBorder("Member details"));
        form.add(fields, BorderLayout.CENTER);
        form.add(buttons, BorderLayout.SOUTH);
        return form;
    }

    /** Search bar above the records table. */
    private JPanel buildTablePanel() {
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.add(new JLabel("Search (name, email or phone):"));
        searchBar.add(searchField);

        table.setRowHeight(24);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] columnWidths = {40, 150, 200, 110, 100, 80, 100, 100, 70, 80};
        for (int i = 0; i < columnWidths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
        }
        table.getColumnModel().getColumn(STATUS_COLUMN).setCellRenderer(new StatusCellRenderer());

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void wireActions() {
        addButton.addActionListener(e -> onAdd());
        updateButton.addActionListener(e -> onUpdate());
        deleteButton.addActionListener(e -> onDelete());
        clearButton.addActionListener(e -> clearForm());
        checkInButton.addActionListener(e -> onCheckIn());
        planBox.addActionListener(e -> showSelectedPlanFee());
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                refreshTable();
            }
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectedMember().ifPresent(this::fillForm);
            }
        });
    }

    /** Trainers can view members and check them in, but cannot create, edit or delete records. */
    private void applyRolePermissions(Role role) {
        if (role.canModifyMembers()) {
            return;
        }
        for (JButton button : List.of(addButton, updateButton, deleteButton)) {
            button.setEnabled(false);
            button.setToolTipText("Admin only");
        }
        for (JTextField field : List.of(nameField, emailField, phoneField, dobField, joinDateField)) {
            field.setEditable(false);
        }
        planBox.setEnabled(false);
    }

    // ------------------------------------------------------------------ CRUD actions

    private void onAdd() {
        runAction(() -> {
            Member added = memberService.addMember(readForm());
            clearForm();
            return "Member '" + added.name() + "' added with ID " + added.id() + ".";
        });
    }

    private void onUpdate() {
        runAction(() -> {
            Member selected = requireSelection();
            Member updated = memberService.updateMember(selected.id(), readForm());
            clearForm();
            return "Member '" + updated.name() + "' updated.";
        });
    }

    private void onDelete() {
        Optional<Member> selected = selectedMember();
        if (selected.isEmpty()) {
            showErrors(new ValidationException("Select a member from the table first."));
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Permanently delete " + selected.get().name() + "?",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            runAction(() -> {
                memberService.deleteMember(selected.get().id());
                clearForm();
                return "Member '" + selected.get().name() + "' deleted.";
            });
        }
    }

    private void onCheckIn() {
        runAction(() -> {
            Member member = requireSelection();
            attendanceService.checkIn(member);
            onAttendanceChanged.run();
            return member.name() + " checked in at "
                    + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) + ".";
        });
    }

    /** Runs an action; shows its success message, or every validation problem if it fails. */
    private void runAction(Supplier<String> action) {
        try {
            String successMessage = action.get();
            refreshTable();
            showStatus(successMessage, GREEN);
        } catch (ValidationException ex) {
            showErrors(ex);
        }
    }

    // ------------------------------------------------------------------ helpers

    private MemberInput readForm() {
        return new MemberInput(nameField.getText(), emailField.getText(), phoneField.getText(),
                dobField.getText(), joinDateField.getText(), (String) planBox.getSelectedItem());
    }

    private void fillForm(Member m) {
        nameField.setText(m.name());
        emailField.setText(m.email());
        phoneField.setText(m.phone());
        dobField.setText(DateUtil.format(m.dateOfBirth()));
        joinDateField.setText(DateUtil.format(m.joinDate()));
        planBox.setSelectedItem(m.plan().getName());
    }

    private void clearForm() {
        table.clearSelection();
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        dobField.setText("");
        joinDateField.setText(DateUtil.format(LocalDate.now()));
        planBox.setSelectedIndex(0);
        showSelectedPlanFee();
    }

    private void showSelectedPlanFee() {
        plans.find((String) planBox.getSelectedItem()).ifPresent(plan ->
                feeLabel.setText(String.format("PKR %,.0f for %d month(s)", plan.getFee(), plan.getDurationMonths())));
    }

    private void refreshTable() {
        shownMembers = memberService.search(searchField.getText());
        LocalDate today = LocalDate.now();
        tableModel.setRowCount(0);
        for (Member m : shownMembers) {
            tableModel.addRow(new Object[]{m.id(), m.name(), m.email(), m.phone(),
                    DateUtil.format(m.dateOfBirth()), m.plan().getName(), DateUtil.format(m.joinDate()),
                    DateUtil.format(m.expiryDate()), m.isActive(today) ? "Active" : "Expired",
                    String.format("%,.0f", m.fee())});
        }
    }

    private Optional<Member> selectedMember() {
        int row = table.getSelectedRow();
        return row < 0 || row >= shownMembers.size() ? Optional.empty() : Optional.of(shownMembers.get(row));
    }

    private Member requireSelection() {
        return selectedMember().orElseThrow(() -> new ValidationException("Select a member from the table first."));
    }

    private void showStatus(String message, Color color) {
        statusLabel.setForeground(color);
        statusLabel.setText(message);
    }

    private void showErrors(ValidationException ex) {
        int count = ex.getErrors().size();
        showStatus("Action failed - " + count + (count == 1 ? " problem" : " problems") + " found.", RED);
        String details = ex.getErrors().stream().map(e -> "\u2022 " + e).collect(Collectors.joining("\n"));
        JOptionPane.showMessageDialog(this, details, "Please fix the following", JOptionPane.ERROR_MESSAGE);
    }

    /** Colours the Status column: green for Active, red for Expired. */
    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                       boolean focused, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, value, selected, focused, row, col);
            if (!selected) {
                c.setForeground("Expired".equals(value) ? RED : GREEN);
            }
            return c;
        }
    }
}
