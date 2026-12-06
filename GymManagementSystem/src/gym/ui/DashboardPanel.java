
package gym.ui;

import gym.model.Member;
import gym.model.AttendanceRecord;
import gym.service.MemberService;
import gym.service.AttendanceService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final MemberService memberService;
    private final AttendanceService attendanceService;

    private final JLabel totalLabel = new JLabel("0");
    private final JLabel activeLabel = new JLabel("0");
    private final JLabel expiredLabel = new JLabel("0");
    private final JLabel attendanceLabel = new JLabel("0");

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{"Member ID", "Member Name", "Check-in Time"}, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final DateTimeFormatter timeFormat =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public DashboardPanel(MemberService memberService,
                          AttendanceService attendanceService) {

        this.memberService = memberService;
        this.attendanceService = attendanceService;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Dashboard heading
        JLabel heading = new JLabel("Gym Dashboard");
        heading.setFont(new Font("Arial", Font.BOLD, 26));

        JLabel subtitle = new JLabel(
                "Overview of your gym's activities and memberships");

        subtitle.setForeground(Color.GRAY);

        JPanel headingPanel = new JPanel(new BorderLayout(5, 5));
        headingPanel.add(heading, BorderLayout.NORTH);
        headingPanel.add(subtitle, BorderLayout.SOUTH);

        add(headingPanel, BorderLayout.NORTH);

        // Statistics cards
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 15, 15));

        cardsPanel.add(createCard("TOTAL MEMBERS",
                totalLabel, new Color(45, 110, 190)));

        cardsPanel.add(createCard("ACTIVE MEMBERSHIPS",
                activeLabel, new Color(35, 145, 90)));

        cardsPanel.add(createCard("EXPIRED MEMBERSHIPS",
                expiredLabel, new Color(190, 65, 65)));

        cardsPanel.add(createCard("TODAY'S ATTENDANCE",
                attendanceLabel, new Color(125, 85, 180)));

        // Recent attendance table
        JTable table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);

        JLabel recentHeading = new JLabel("Recent Attendance");
        recentHeading.setFont(new Font("Arial", Font.BOLD, 18));

        JPanel recentPanel = new JPanel(new BorderLayout(5, 10));
        recentPanel.add(recentHeading, BorderLayout.NORTH);
        recentPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Center layout
        JPanel centerPanel = new JPanel(new BorderLayout(15, 20));
        centerPanel.add(cardsPanel, BorderLayout.NORTH);
        centerPanel.add(recentPanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        refresh();
    }

    private JPanel createCard(String title, JLabel value, Color color) {

        JPanel card = new JPanel(new BorderLayout(5, 15));

        card.setBackground(color);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker()),
                BorderFactory.createEmptyBorder(18, 15, 18, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 12));

        value.setForeground(Color.WHITE);
        value.setFont(new Font("Arial", Font.BOLD, 32));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    public void refresh() {

        List<Member> members = memberService.getAllMembers();

        LocalDate today = LocalDate.now();

        long active = members.stream()
                .filter(member -> member.isActive(today))
                .count();

        long expired = members.size() - active;

        List<AttendanceRecord> records = attendanceService.getLog();

        long todayAttendance = records.stream()
                .filter(record ->
                        record.timestamp().toLocalDate().equals(today))
                .count();

        totalLabel.setText(String.valueOf(members.size()));
        activeLabel.setText(String.valueOf(active));
        expiredLabel.setText(String.valueOf(expired));
        attendanceLabel.setText(String.valueOf(todayAttendance));

        // Display latest attendance records
        tableModel.setRowCount(0);

        for (int i = 0; i < Math.min(records.size(), 8); i++) {

            AttendanceRecord record = records.get(i);

            tableModel.addRow(new Object[]{
                    record.memberId(),
                    record.memberName(),
                    record.timestamp().format(timeFormat)
            });
        }
    }
}

