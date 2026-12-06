package gym.service;

import gym.model.PlanRegistry;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/** Checks every field of a {@link MemberInput} and reports all problems at once. Only validation lives here (SRP). */
public class MemberValidator {

    private static final Pattern NAME = Pattern.compile("^[A-Za-z][A-Za-z .'-]{1,49}$");
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^(\\+92|0)3\\d{9}$"); // Pakistani mobile number
    private static final int MIN_AGE = 12;
    private static final int MAX_AGE = 100;

    private final PlanRegistry plans;

    public MemberValidator(PlanRegistry plans) {
        this.plans = plans;
    }

    public List<String> validate(MemberInput in) {
        List<String> errors = new ArrayList<>();
        LocalDate today = LocalDate.now();

        if (!NAME.matcher(in.name()).matches()) {
            errors.add("Name must be 2-50 characters and may only contain letters, spaces, . ' and -");
        }
        if (!EMAIL.matcher(in.email()).matches()) {
            errors.add("Email is not valid (example: ali@example.com).");
        }
        if (!PHONE.matcher(in.phone()).matches()) {
            errors.add("Phone must be a Pakistani mobile number (example: 0300-1234567 or +923001234567).");
        }
        validateDateOfBirth(in.dateOfBirth(), today, errors);
        validateJoinDate(in.joinDate(), today, errors);
        if (plans.find(in.planName()).isEmpty()) {
            errors.add("Please select a membership plan.");
        }
        return errors;
    }

    private void validateDateOfBirth(String text, LocalDate today, List<String> errors) {
        Optional<LocalDate> dob = DateUtil.parse(text);
        if (dob.isEmpty()) {
            errors.add("Date of birth must be a real date in " + DateUtil.PATTERN_HINT + " format (example: 15/08/2001).");
        } else if (dob.get().isAfter(today)) {
            errors.add("Date of birth cannot be in the future.");
        } else {
            int age = Period.between(dob.get(), today).getYears();
            if (age < MIN_AGE || age > MAX_AGE) {
                errors.add("Member age must be between " + MIN_AGE + " and " + MAX_AGE + " years.");
            }
        }
    }

    private void validateJoinDate(String text, LocalDate today, List<String> errors) {
        Optional<LocalDate> joined = DateUtil.parse(text);
        if (joined.isEmpty()) {
            errors.add("Join date must be a real date in " + DateUtil.PATTERN_HINT + " format.");
        } else if (joined.get().isAfter(today)) {
            errors.add("Join date cannot be in the future.");
        }
    }
}
