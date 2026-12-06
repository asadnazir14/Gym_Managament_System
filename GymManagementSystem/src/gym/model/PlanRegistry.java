package gym.model;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Holds every plan the gym offers.
 * To introduce a new plan: create a class implementing {@link MembershipPlan}
 * and add one register(...) line below. Nothing else changes (OCP).
 */
public class PlanRegistry {

    private final Map<String, MembershipPlan> plans = new LinkedHashMap<>();

    public PlanRegistry() {
        register(new MonthlyPlan());
        register(new QuarterlyPlan());
        register(new YearlyPlan());
        register(new StudentPlan());
    }

    public void register(MembershipPlan plan) {
        plans.put(plan.getName(), plan);
    }

    public Optional<MembershipPlan> find(String name) {
        return Optional.ofNullable(plans.get(name));
    }

    public Collection<MembershipPlan> all() {
        return plans.values();
    }
}
