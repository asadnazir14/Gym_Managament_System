package gym.model;

import java.time.LocalDate;

/**
 * Abstraction for a membership plan (Open/Closed Principle).
 * The rest of the system only depends on this interface, so a new plan
 * can be added by writing one new class and registering it in
 * {@link PlanRegistry} - no existing code has to be modified.
 */
public interface MembershipPlan {

    /** Price of one month at the standard rate, in PKR. */
    double BASE_MONTHLY_FEE = 3000.0;

    String getName();

    int getDurationMonths();

    /** Total fee for the whole plan, in PKR. Each plan has its own pricing rule. */
    double getFee();

    default LocalDate expiryFrom(LocalDate joinDate) {
        return joinDate.plusMonths(getDurationMonths());
    }
}
