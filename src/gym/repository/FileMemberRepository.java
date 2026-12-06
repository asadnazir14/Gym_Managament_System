package gym.repository;

import gym.model.Member;
import gym.model.MembershipPlan;
import gym.model.PlanRegistry;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Stores members in a text file. Data is loaded once at start-up and the
 * file is rewritten after every change, so nothing is lost when the app closes.
 * Row format: id|name|email|phone|dateOfBirth|planName|joinDate
 */
public class FileMemberRepository implements MemberRepository {

    private static final int COLUMN_COUNT = 7;

    private final Path file;
    private final PlanRegistry plans;
    private final List<Member> members = new ArrayList<>();

    public FileMemberRepository(Path file, PlanRegistry plans) {
        this.file = file;
        this.plans = plans;
        load();
    }

    @Override
    public List<Member> findAll() {
        return List.copyOf(members);
    }

    @Override
    public Optional<Member> findById(int id) {
        return members.stream().filter(m -> m.id() == id).findFirst();
    }

    @Override
    public Member add(Member member) {
        Member saved = member.withId(nextId());
        members.add(saved);
        save();
        return saved;
    }

    @Override
    public boolean update(Member updated) {
        for (int i = 0; i < members.size(); i++) {
            if (members.get(i).id() == updated.id()) {
                members.set(i, updated);
                save();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean delete(int id) {
        boolean removed = members.removeIf(m -> m.id() == id);
        if (removed) {
            save();
        }
        return removed;
    }

    private int nextId() {
        return members.stream().mapToInt(Member::id).max().orElse(0) + 1;
    }

    private void load() {
        for (String[] c : CsvFile.read(file)) {
            try {
                Optional<MembershipPlan> plan = c.length == COLUMN_COUNT ? plans.find(c[5]) : Optional.empty();
                if (plan.isEmpty()) {
                    throw new IllegalArgumentException("unknown plan or wrong column count");
                }
                members.add(new Member(Integer.parseInt(c[0]), c[1], c[2], c[3],
                        LocalDate.parse(c[4]), LocalDate.parse(c[6]), plan.get()));
            } catch (RuntimeException e) {
                System.err.println("Skipping unreadable row: " + String.join("|", c) + " (" + e.getMessage() + ")");
            }
        }
    }

    private void save() {
        List<String[]> rows = new ArrayList<>();
        for (Member m : members) {
            rows.add(new String[]{String.valueOf(m.id()), m.name(), m.email(), m.phone(),
                    m.dateOfBirth().toString(), m.plan().getName(), m.joinDate().toString()});
        }
        CsvFile.write(file, rows);
    }
}
