package gym.model;

/** One month at a 40% student discount. */
public class StudentPlan implements MembershipPlan {
    private static final double DISCOUNT = 0.40;

    @Override public String getName() { return "Student"; }
    @Override public int getDurationMonths() { return 1; }
    @Override public double getFee() { return BASE_MONTHLY_FEE * (1 - DISCOUNT); }
}
