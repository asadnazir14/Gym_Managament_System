package gym;

import gym.model.PlanRegistry;
import gym.repository.FileAttendanceRepository;
import gym.repository.FileMemberRepository;
import gym.service.AttendanceService;
import gym.service.AuthService;
import gym.service.MemberService;
import gym.service.MemberValidator;
import gym.ui.LoginFrame;
import gym.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Path;

/** Entry point: wires the three layers together (data -> business -> presentation) and shows the login window. */
public class Main {

    private static final Path DATA_DIR = Path.of("data");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            useNimbusLookAndFeel();

            PlanRegistry plans = new PlanRegistry();
            MemberService memberService = new MemberService(
                    new FileMemberRepository(DATA_DIR.resolve("members.txt"), plans),
                    plans,
                    new MemberValidator(plans));
            AttendanceService attendanceService =
                    new AttendanceService(new FileAttendanceRepository(DATA_DIR.resolve("attendance.txt")));

            new LoginFrame(new AuthService(),
                    role -> new MainFrame(role, memberService, attendanceService, plans).setVisible(true))
                    .setVisible(true);
        });
    }

    private static void useNimbusLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception ignored) {
            // fall back to the default look and feel
        }
    }
}
