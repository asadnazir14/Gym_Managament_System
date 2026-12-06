package gym.service;

import gym.model.Member;
import gym.model.MembershipPlan;
import gym.model.PlanRegistry;
import gym.repository.MemberRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Business logic for members: validate, then create / read / update / delete.
 * Knows nothing about Swing (presentation) or files (data) - only the interfaces.
 */
public class MemberService {

    private final MemberRepository repository;
    private final PlanRegistry plans;
    private final MemberValidator validator;

    public MemberService(MemberRepository repository, PlanRegistry plans, MemberValidator validator) {
        this.repository = repository;
        this.plans = plans;
        this.validator = validator;
    }

    // ---- Create ----
    public Member addMember(MemberInput input) {
        return repository.add(buildValidMember(0, input));
    }

    // ---- Read ----
    public List<Member> getAllMembers() {
        return repository.findAll();
    }

    /** Case-insensitive match on name, email or phone. An empty keyword returns everyone. */
    public List<Member> search(String keyword) {
        String key = keyword == null ? "" : keyword.trim().toLowerCase();
        return repository.findAll().stream()
                .filter(m -> key.isEmpty()
                        || m.name().toLowerCase().contains(key)
                        || m.email().toLowerCase().contains(key)
                        || m.phone().contains(key))
                .toList();
    }

    // ---- Update ----
    public Member updateMember(int id, MemberInput input) {
        requireExisting(id);
        Member updated = buildValidMember(id, input);
        repository.update(updated);
        return updated;
    }

    // ---- Delete ----
    public void deleteMember(int id) {
        if (!repository.delete(id)) {
            throw new ValidationException("Member #" + id + " no longer exists.");
        }
    }

    private void requireExisting(int id) {
        repository.findById(id).orElseThrow(() -> new ValidationException("Member #" + id + " no longer exists."));
    }

    /** Validates the raw input (plus the unique-email rule) and converts it to a Member, or throws. */
    private Member buildValidMember(int id, MemberInput input) {
        List<String> errors = new ArrayList<>(validator.validate(input));
        if (isEmailTakenByAnotherMember(input.email(), id)) {
            errors.add("This email is already registered to another member.");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        MembershipPlan plan = plans.find(input.planName()).orElseThrow();
        LocalDate dob = DateUtil.parse(input.dateOfBirth()).orElseThrow();
        LocalDate joined = DateUtil.parse(input.joinDate()).orElseThrow();
        return new Member(id, input.name(), input.email(), input.phone(), dob, joined, plan);
    }

    private boolean isEmailTakenByAnotherMember(String email, int ownId) {
        return repository.findAll().stream()
                .anyMatch(m -> m.id() != ownId && m.email().equalsIgnoreCase(email));
    }
}
