package gym;

import gym.model.Member;
import gym.model.MembershipPlan;
import gym.model.PlanRegistry;
import gym.repository.FileAttendanceRepository;
import gym.repository.FileMemberRepository;
import gym.service.AttendanceService;
import gym.service.AuthService;
import gym.service.DateUtil;
import gym.service.MemberInput;
import gym.service.MemberService;
import gym.service.MemberValidator;
import gym.service.ValidationException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Dependency-free test runner (no JUnit needed).
 * Run: java -cp out gym.SmokeTest   (after compiling src and test together)
 */
public class SmokeTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        testDateValidation();
        testFieldValidation();
        testCrudAndPersistence();
        testDuplicateEmail();
        testCheckInRules();
        testOpenClosedPrinciple();
        testLogin();
        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testDateValidation() {
        check("rejects 45/02/2026", DateUtil.parse("45/02/2026").isEmpty());
        check("rejects 30/02/2026", DateUtil.parse("30/02/2026").isEmpty());
        check("rejects 29/02/2025 (not a leap year)", DateUtil.parse("29/02/2025").isEmpty());
        check("rejects text", DateUtil.parse("abc").isEmpty());
        check("rejects 2-digit year", DateUtil.parse("01/01/26").isEmpty());
        check("accepts 29/02/2024 (leap year)", DateUtil.parse("29/02/2024").isPresent());
        check("accepts 15/08/2001", DateUtil.parse("15/08/2001").isPresent());
    }

    private static void testFieldValidation() {
        MemberValidator v = new MemberValidator(new PlanRegistry());
        check("valid input has no errors", v.validate(input("Ali Khan", "ali@example.com", "0300-1234567", "15/08/2001", today(), "Monthly")).isEmpty());
        check("empty name rejected", !v.validate(input("", "ali@example.com", "03001234567", "15/08/2001", today(), "Monthly")).isEmpty());
        check("digits in name rejected", !v.validate(input("Ali123", "ali@example.com", "03001234567", "15/08/2001", today(), "Monthly")).isEmpty());
        check("bad email rejected", !v.validate(input("Ali", "ali@", "03001234567", "15/08/2001", today(), "Monthly")).isEmpty());
        check("short phone rejected", !v.validate(input("Ali", "ali@example.com", "0300123", "15/08/2001", today(), "Monthly")).isEmpty());
        check("+92 phone accepted", v.validate(input("Ali", "ali@example.com", "+923001234567", "15/08/2001", today(), "Monthly")).isEmpty());
        check("future DOB rejected", !v.validate(input("Ali", "ali@example.com", "03001234567", "01/01/2999", today(), "Monthly")).isEmpty());
        check("age 5 rejected", !v.validate(input("Ali", "ali@example.com", "03001234567", DateUtil.format(LocalDate.now().minusYears(5)), today(), "Monthly")).isEmpty());
        check("future join date rejected", !v.validate(input("Ali", "ali@example.com", "03001234567", "15/08/2001", "01/01/2999", "Monthly")).isEmpty());
        check("unknown plan rejected", !v.validate(input("Ali", "ali@example.com", "03001234567", "15/08/2001", today(), "Gold")).isEmpty());
        check("all problems reported together", v.validate(input("", "x", "1", "45/02/2026", "99/99/9999", "")).size() == 6);
    }

    private static void testCrudAndPersistence() throws Exception {
        Path dir = Files.createTempDirectory("gym-test");
        PlanRegistry plans = new PlanRegistry();
        MemberService service = memberService(dir, plans);

        Member ali = service.addMember(input("Ali Khan", "ali@example.com", "0300-1234567", "15/08/2001", today(), "Quarterly"));
        Member sara = service.addMember(input("Sara Noor", "sara@example.com", "03211234567", "02/03/1999", today(), "Student"));
        check("CREATE assigns ids 1 and 2", ali.id() == 1 && sara.id() == 2);
        check("phone stored without dashes", ali.phone().equals("03001234567"));
        check("READ returns 2 members", service.getAllMembers().size() == 2);
        check("SEARCH by name finds 1", service.search("sara").size() == 1);
        check("SEARCH by phone finds 1", service.search("0300").size() == 1);

        service.updateMember(ali.id(), input("Ali Raza", "ali@example.com", "03001234567", "15/08/2001", today(), "Yearly"));
        Member reloaded = memberService(dir, plans).getAllMembers().stream().filter(m -> m.id() == 1).findFirst().orElseThrow();
        check("UPDATE persisted to file", reloaded.name().equals("Ali Raza") && reloaded.plan().getName().equals("Yearly"));

        service.deleteMember(sara.id());
        check("DELETE persisted to file", memberService(dir, plans).getAllMembers().size() == 1);
        Member bilal = service.addMember(input("Bilal", "bilal@example.com", "03451234567", "01/01/2000", today(), "Monthly"));
        check("new id is highest existing id + 1", bilal.id() == 2);
        Member carol = service.addMember(input("Carol", "carol@example.com", "03461234567", "01/01/2000", today(), "Monthly"));
        service.deleteMember(bilal.id());
        Member dina = service.addMember(input("Dina", "dina@example.com", "03471234567", "01/01/2000", today(), "Monthly"));
        check("id gap left by a middle delete is not reused", carol.id() == 3 && dina.id() == 4);
        expectFailure("update of missing member fails", () -> service.updateMember(99, input("Zed", "z@example.com", "03001234567", "01/01/2000", today(), "Monthly")));
        expectFailure("delete of missing member fails", () -> service.deleteMember(99));
    }

    private static void testDuplicateEmail() throws Exception {
        MemberService service = memberService(Files.createTempDirectory("gym-test"), new PlanRegistry());
        Member a = service.addMember(input("Ali", "ali@example.com", "03001234567", "15/08/2001", today(), "Monthly"));
        expectFailure("duplicate email rejected on add", () -> service.addMember(input("Other", "ALI@example.com", "03211234567", "15/08/2001", today(), "Monthly")));
        check("member can keep own email on update", service.updateMember(a.id(), input("Ali Two", "ali@example.com", "03001234567", "15/08/2001", today(), "Monthly")).name().equals("Ali Two"));
    }

    private static void testCheckInRules() throws Exception {
        Path dir = Files.createTempDirectory("gym-test");
        MemberService members = memberService(dir, new PlanRegistry());
        AttendanceService attendance = new AttendanceService(new FileAttendanceRepository(dir.resolve("attendance.txt")));

        Member active = members.addMember(input("Ali", "ali@example.com", "03001234567", "15/08/2001", today(), "Monthly"));
        Member expired = members.addMember(input("Old Member", "old@example.com", "03211234567", "15/08/2001", "01/01/2024", "Monthly"));

        attendance.checkIn(active);
        check("check-in is logged", attendance.getLog().size() == 1);
        expectFailure("second check-in same day rejected", () -> attendance.checkIn(active));
        expectFailure("expired membership cannot check in", () -> attendance.checkIn(expired));
        check("attendance persisted", new FileAttendanceRepository(dir.resolve("attendance.txt")).findAll().size() == 1);
    }

    /** A brand-new plan works through the existing code without modifying any existing class. */
    private static void testOpenClosedPrinciple() throws Exception {
        PlanRegistry plans = new PlanRegistry();
        plans.register(new MembershipPlan() {
            @Override public String getName() { return "Platinum"; }
            @Override public int getDurationMonths() { return 6; }
            @Override public double getFee() { return 15000; }
        });
        MemberService service = new MemberService(
                new FileMemberRepository(Files.createTempDirectory("gym-test").resolve("m.txt"), plans), plans, new MemberValidator(plans));
        Member m = service.addMember(input("Ali", "ali@example.com", "03001234567", "15/08/2001", "31/07/2026", "Platinum"));
        check("new plan accepted without changing existing code", m.plan().getName().equals("Platinum"));
        check("new plan expiry uses its own duration", DateUtil.format(m.expiryDate()).equals("31/01/2027"));
    }

    private static void testLogin() {
        AuthService auth = new AuthService();
        check("admin login", auth.login("admin", "admin123").isPresent());
        check("wrong password rejected", auth.login("admin", "nope").isEmpty());
        check("unknown user rejected", auth.login("ghost", "x").isEmpty());
        check("null-safe", auth.login(null, null).isEmpty());
    }

    // ---- tiny helpers ----
    private static MemberService memberService(Path dir, PlanRegistry plans) {
        return new MemberService(new FileMemberRepository(dir.resolve("members.txt"), plans), plans, new MemberValidator(plans));
    }

    private static MemberInput input(String name, String email, String phone, String dob, String joined, String plan) {
        return new MemberInput(name, email, phone, dob, joined, plan);
    }

    private static String today() {
        return DateUtil.format(LocalDate.now());
    }

    private static void expectFailure(String name, Runnable action) {
        try {
            action.run();
            check(name, false);
        } catch (ValidationException e) {
            check(name, true);
        }
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("  PASS  " + name);
        } else {
            failed++;
            System.out.println("  FAIL  " + name);
        }
    }
}
