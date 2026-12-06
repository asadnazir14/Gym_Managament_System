package gym.ui;

import gym.model.AttendanceRecord;
import gym.service.AttendanceService;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.time.format.DateTimeFormatter;

/** Read-only table of gym visits, newest first. */
class AttendancePanel extends JPanel {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm");
    private static final String[] COLUMNS = {"Member ID", "Member Name", "Checked in at"};

    private final AttendanceService attendanceService;
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    AttendancePanel(AttendanceService attendanceService) {
        super(new BorderLayout());
        this.attendanceService = attendanceService;

        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setFillsViewportHeight(true);

        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    void refresh() {
        tableModel.setRowCount(0);
        for (AttendanceRecord r : attendanceService.getLog()) {
            tableModel.addRow(new Object[]{r.memberId(), r.memberName(), r.timestamp().format(TIME_FORMAT)});
        }
    }
}
