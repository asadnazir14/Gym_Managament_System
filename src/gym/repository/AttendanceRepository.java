package gym.repository;

import gym.model.AttendanceRecord;

import java.util.List;

/** Data-layer contract for storing gym visits. */
public interface AttendanceRepository {
    List<AttendanceRecord> findAll();

    void add(AttendanceRecord record);
}
