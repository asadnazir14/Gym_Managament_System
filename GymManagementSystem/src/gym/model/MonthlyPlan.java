package gym.model;

/** One month at the standard rate. */
public class MonthlyPlan implements MembershipPlan {
    @Override public String getName() { return "Monthly"; }
    @Override public int getDurationMonths() { return 1; }
    @Override public double getFee() { return BASE_MONTHLY_FEE; }
}
