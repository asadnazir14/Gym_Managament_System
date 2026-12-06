package gym.model;

import java.time.LocalDateTime;

/** One gym visit by a member. */
public record AttendanceRecord(int memberId, String memberName, LocalDateTime timestamp) {
}
