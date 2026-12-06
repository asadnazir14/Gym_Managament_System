# Gym Management System

SDA Assignment 5 - BS (CS 3B), Fall 2026 - Scenario: **Gym Management System**
A Java Swing desktop application that implements the design decisions from Assignment 4
(SRP, OCP, modular design, role-based login, three-tier architecture, iterative development).

## Features
- **Members (full CRUD):** add, view, update and delete members; live search by name, email or phone.
- **Membership plans (OCP):** Monthly, Quarterly, Yearly, Student - each with its own duration and fee; expiry date and Active/Expired status are calculated automatically.
- **Attendance:** check a member in (once per day, blocked if the membership has expired) and view the visit log.
- **Role-based login:** `admin` can manage members; `trainer` can view members and check them in.
- **Input validation:** impossible dates (e.g. `45/02/2026`), bad emails, bad phone numbers, duplicate emails, etc. - all problems are listed together.
- **Persistent data:** saved to `data/members.txt` and `data/attendance.txt`, so nothing is lost when the app closes.

## Requirements
JDK 17 or newer (the code uses `record` types). No external libraries.

## Build and run
Run all commands from the project folder (the `data/` folder is created there).

macOS / Linux:
```
javac -d out $(find src -name "*.java")
java -cp out gym.Main
```
Windows (Command Prompt):
```
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
java -cp out gym.Main
```

**Demo accounts:** `admin / admin123` and `trainer / trainer123`

## Run the automated tests
41 checks covering validation, CRUD, file persistence, business rules, OCP and login (no JUnit needed):
```
javac -d out $(find src test -name "*.java")
java -cp out gym.SmokeTest
```
(Windows: `dir /s /b src\*.java test\*.java > sources.txt`, then `javac -d out @sources.txt`.)

## Project structure (three tiers)
```
src/gym/
  Main.java                      wires the layers together and starts the app
  model/                         shared data types
    Member, AttendanceRecord, Role
    MembershipPlan (interface) + MonthlyPlan, QuarterlyPlan, YearlyPlan, StudentPlan
    PlanRegistry                 the list of plans on offer
  repository/                    DATA layer
    MemberRepository, AttendanceRepository          (interfaces)
    FileMemberRepository, FileAttendanceRepository  (file storage), CsvFile (shared helper)
  service/                       BUSINESS LOGIC layer
    MemberService, AttendanceService, AuthService
    MemberValidator, MemberInput, DateUtil, ValidationException
  ui/                            PRESENTATION layer (Swing)
    LoginFrame, MainFrame, MemberPanel, AttendancePanel, FormUtil
test/gym/SmokeTest.java          automated checks
```
Dependencies only point downwards: `ui -> service -> repository (interface) <- File...Repository`.

## Where the design principles are visible
- **SRP:** every class has one job - `MemberValidator` only validates, `MemberService` only runs member workflows, `FileMemberRepository` only stores members, `MemberPanel` only draws the member screen, and so on.
- **OCP:** `MemberService`, the UI and the repository only know the `MembershipPlan` interface. A new plan needs one new class and one line in `PlanRegistry` - nothing else changes (proved by `SmokeTest.testOpenClosedPrinciple`).
- **Dependency inversion (bonus):** services depend on the repository *interfaces*, so file storage can be swapped for a real database (JDBC) by writing one new class.

### Adding a new plan (example)
```java
public class PlatinumPlan implements MembershipPlan {
    @Override public String getName() { return "Platinum"; }
    @Override public int getDurationMonths() { return 6; }
    @Override public double getFee() { return 15000; }
}
// then in PlanRegistry's constructor:  register(new PlatinumPlan());
```

## Suggested 3-minute demo video
| Time | Show |
|------|------|
| 0:00 | Login: wrong password first, then `admin / admin123` |
| 0:20 | **Create:** add two members; point out the plan fee label |
| 0:50 | **Validation:** try `45/02/2026`, a bad email, a short phone, then a duplicate email |
| 1:20 | **Read:** the table (Active/Expired colours) and the search box |
| 1:35 | **Update:** click a row, change the name/plan, press Update Selected |
| 1:55 | **Delete:** press Delete Selected, show the confirmation |
| 2:10 | **Attendance:** check in a member, open the Attendance Log tab, try a second check-in and an expired member |
| 2:35 | Log in as `trainer` - Add/Update/Delete are disabled |
| 2:50 | 10-second code tour: the packages and `PlanRegistry` |

## Known limitations / future iterations
- Trainer management, workout plans and a payment history are planned for later iterations (see report).
- Storage is file-based behind a repository interface; replacing it with SQLite/MySQL is a future step.
- Demo passwords are hard-coded; a real system would store hashed passwords.
