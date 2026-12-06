package gym.model;

/** Twelve months with a 20% discount. */
public class YearlyPlan implements MembershipPlan {
    private static final double DISCOUNT = 0.20;

    @Override public String getName() { return "Yearly"; }
    @Override public int getDurationMonths() { return 12; }
    @Override public double getFee() { return BASE_MONTHLY_FEE * getDurationMonths() * (1 - DISCOUNT); }
}
