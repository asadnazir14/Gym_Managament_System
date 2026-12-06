package gym.model;

import java.time.LocalDate;

/** A gym member. Immutable: an update creates a new Member with the same id. */
public record Member(int id, String name, String email, String phone,
                     LocalDate dateOfBirth, LocalDate joinDate, MembershipPlan plan) {

    public LocalDate expiryDate() {
        return plan.expiryFrom(joinDate);
    }

    public boolean isActive(LocalDate today) {
        return !today.isAfter(expiryDate());
    }

    public double fee() {
        return plan.getFee();
    }

    public Member withId(int newId) {
        return new Member(newId, name, email, phone, dateOfBirth, joinDate, plan);
    }
}
