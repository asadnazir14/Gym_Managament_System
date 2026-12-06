
package gym.ui;

import gym.model.PlanRegistry;
import gym.model.Role;
import gym.service.AttendanceService;
import gym.service.MemberService;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;

public class MainFrame extends JFrame {

    public MainFrame(
            Role role,
            MemberService memberService,
            AttendanceService attendanceService,
            PlanRegistry plans) {

        super("Gym Management System - logged in as " + role);

        // Create all application panels
        DashboardPanel dashboardPanel =
                new DashboardPanel(memberService, attendanceService);

        AttendancePanel attendancePanel =
                new AttendancePanel(attendanceService);

        ReportsPanel reportsPanel =
                new ReportsPanel(memberService, attendanceService);

        MemberPanel memberPanel =
                new MemberPanel(
                        role,
                        memberService,
                        attendanceService,
                        plans,
                        () -> {
                            attendancePanel.refresh();
                            dashboardPanel.refresh();
                            reportsPanel.refresh();
                        }
                );

        // Application navigation
        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Dashboard", dashboardPanel);
        tabs.addTab("Members", memberPanel);
        tabs.addTab("Attendance Log", attendancePanel);
        tabs.addTab("Reports & Analytics", reportsPanel);

        // Refresh reports whenever the tab is opened
        tabs.addChangeListener(e -> {

            if (tabs.getSelectedComponent() == dashboardPanel) {
                dashboardPanel.refresh();
            }

            if (tabs.getSelectedComponent() == attendancePanel) {
                attendancePanel.refresh();
            }

            if (tabs.getSelectedComponent() == reportsPanel) {
                reportsPanel.refresh();
            }
        });

        setContentPane(tabs);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setSize(1300, 750);

        setLocationRelativeTo(null);
    }
}
