
package gym.ui;
import gym.model.Member;
import gym.model.AttendanceRecord;
import gym.service.MemberService;
import gym.service.AttendanceService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.text.NumberFormat;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class ReportsPanel extends JPanel {

    private final MemberService memberService;
    private final AttendanceService attendanceService;

    private final JLabel totalLabel = new JLabel("0");
    private final JLabel activeLabel = new JLabel("0");
    private final JLabel expiredLabel = new JLabel("0");
    private final JLabel visitsLabel = new JLabel("0");

    private final DefaultTableModel planModel =
            new DefaultTableModel(
                    new String[]{"Plan", "Members", "Active", "Fees (PKR)"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final BarChartPanel chart = new BarChartPanel();

    public ReportsPanel(MemberService memberService,
                        AttendanceService attendanceService) {

        this.memberService = memberService;
        this.attendanceService = attendanceService;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("Reports & Analytics");
        heading.setFont(new Font("Arial", Font.BOLD, 26));

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 12));

        cards.add(createCard("TOTAL MEMBERS", totalLabel, new Color(45, 110, 190)));
        cards.add(createCard("ACTIVE MEMBERS", activeLabel, new Color(35, 145, 90)));
        cards.add(createCard("EXPIRED MEMBERS", expiredLabel, new Color(190, 65, 65)));
        cards.add(createCard("LAST 7 DAYS VISITS", visitsLabel, new Color(125, 85, 180)));

        JTable table = new JTable(planModel);
        table.setRowHeight(28);

        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.add(new JLabel("Membership Plan Distribution"), BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel chartPanel = new JPanel(new BorderLayout(5, 5));
        chartPanel.add(new JLabel("Attendance - Last 7 Days"), BorderLayout.NORTH);
        chartPanel.add(chart, BorderLayout.CENTER);

        JPanel reports = new JPanel(new GridLayout(1, 2, 15, 15));
        reports.add(tablePanel);
        reports.add(chartPanel);

        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.add(cards, BorderLayout.NORTH);
        center.add(reports, BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh Reports");
        refreshButton.addActionListener(e -> refresh());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(refreshButton);

        add(heading, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refresh();
    }

    private JPanel createCard(String title, JLabel value, Color color) {
        JPanel panel = new JPanel(new BorderLayout(5, 15));
        panel.setBackground(color);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 12, 15, 12));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 11));

        value.setForeground(Color.WHITE);
        value.setFont(new Font("Arial", Font.BOLD, 30));

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(value, BorderLayout.CENTER);

        return panel;
    }

    public void refresh() {

        List<Member> members = memberService.getAllMembers();
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(6);

        long active = members.stream()
                .filter(m -> m.isActive(today))
                .count();

        totalLabel.setText(String.valueOf(members.size()));
        activeLabel.setText(String.valueOf(active));
        expiredLabel.setText(String.valueOf(members.size() - active));

        Map<String, int[]> plans = new TreeMap<>();
        Map<String, Double> fees = new TreeMap<>();

        for (Member m : members) {
            String name = m.plan().getClass().getSimpleName().replace("Plan", "");

            plans.putIfAbsent(name, new int[2]);

            plans.get(name)[0]++;

            if (m.isActive(today)) {
                plans.get(name)[1]++;
            }

            fees.merge(name, m.fee(), Double::sum);
        }

        planModel.setRowCount(0);

        for (String name : plans.keySet()) {
            planModel.addRow(new Object[]{
                    name,
                    plans.get(name)[0],
                    plans.get(name)[1],
                    NumberFormat.getNumberInstance(Locale.US).format(fees.get(name))
            });
        }

        Map<LocalDate, Integer> daily = new LinkedHashMap<>();

        for (int i = 0; i < 7; i++) {
            daily.put(start.plusDays(i), 0);
        }

        long visits = 0;

        for (AttendanceRecord r : attendanceService.getLog()) {
            LocalDate date = r.timestamp().toLocalDate();

            if (!date.isBefore(start) && !date.isAfter(today)) {
                daily.merge(date, 1, Integer::sum);
                visits++;
            }
        }

        visitsLabel.setText(String.valueOf(visits));

        Map<String, Integer> chartData = new LinkedHashMap<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");

        daily.forEach((date, count) ->
                chartData.put(date.format(formatter), count));

        chart.setData(chartData);
    }

    private static class BarChartPanel extends JPanel {

        private Map<String, Integer> data = new LinkedHashMap<>();

        BarChartPanel() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(400, 300));
            setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        }

        void setData(Map<String, Integer> data) {
            this.data = new LinkedHashMap<>(data);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            int left = 40;
            int top = 25;
            int bottom = 45;
            int width = getWidth() - 55;
            int height = getHeight() - top - bottom;

            int max = Math.max(1,
                    data.values().stream().mapToInt(Integer::intValue).max().orElse(1));

            int slot = width / Math.max(1, data.size());
            int barWidth = Math.max(8, slot / 2);

            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(left, top + height, left + width, top + height);

            int i = 0;

            for (Map.Entry<String, Integer> entry : data.entrySet()) {
                int x = left + i * slot + (slot - barWidth) / 2;
                int barHeight = entry.getValue() * height / max;
                int y = top + height - barHeight;

                g2.setColor(new Color(45, 120, 200));
                g2.fillRoundRect(x, y, barWidth, barHeight, 8, 8);

                g2.setColor(Color.BLACK);
                g2.drawString(String.valueOf(entry.getValue()), x, y - 5);
                g2.drawString(entry.getKey(), x - 3, getHeight() - 15);

                i++;
            }

            g2.dispose();
        }
    }
}

