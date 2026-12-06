package gym.model;

/** Three months with a 10% discount. */
public class QuarterlyPlan implements MembershipPlan {
    private static final double DISCOUNT = 0.10;

    @Override public String getName() { return "Quarterly"; }
    @Override public int getDurationMonths() { return 3; }
    @Override public double getFee() { return BASE_MONTHLY_FEE * getDurationMonths() * (1 - DISCOUNT); }
}
