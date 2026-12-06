package gym.service;

import gym.model.AttendanceRecord;
import gym.model.Member;
import gym.repository.AttendanceRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/** Attendance module: gym check-ins and the visit log (kept separate from member management - SRP). */
public class AttendanceService {

    private final AttendanceRepository repository;

    public AttendanceService(AttendanceRepository repository) {
        this.repository = repository;
    }

    public AttendanceRecord checkIn(Member member) {
        LocalDate today = LocalDate.now();
        if (!member.isActive(today)) {
            throw new ValidationException(member.name() + "'s membership expired on "
                    + DateUtil.format(member.expiryDate()) + ". Please renew before check-in.");
        }
        boolean alreadyCheckedIn = repository.findAll().stream()
                .anyMatch(r -> r.memberId() == member.id() && r.timestamp().toLocalDate().equals(today));
        if (alreadyCheckedIn) {
            throw new ValidationException(member.name() + " has already checked in today.");
        }
        AttendanceRecord record = new AttendanceRecord(member.id(), member.name(), LocalDateTime.now());
        repository.add(record);
        return record;
    }

    /** All visits, newest first. */
    public List<AttendanceRecord> getLog() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(AttendanceRecord::timestamp).reversed())
                .toList();
    }
}
