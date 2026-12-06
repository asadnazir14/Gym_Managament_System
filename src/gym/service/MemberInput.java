package gym.service;

/**
 * Raw text exactly as typed by the user in the form.
 * The UI only collects text; turning it into a valid Member is the service's job.
 */
public record MemberInput(String name, String email, String phone,
                          String dateOfBirth, String joinDate, String planName) {

    public MemberInput {
        name = clean(name);
        email = clean(email);
        phone = clean(phone).replaceAll("[\\s-]", ""); // "0300-123 4567" -> "03001234567"
        dateOfBirth = clean(dateOfBirth);
        joinDate = clean(joinDate);
        planName = clean(planName);
    }

    private static String clean(String text) {
        return text == null ? "" : text.trim();
    }
}
