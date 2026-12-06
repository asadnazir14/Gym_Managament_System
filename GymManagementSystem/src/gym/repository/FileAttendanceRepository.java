package gym.repository;

import gym.model.AttendanceRecord;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Stores gym visits in a text file. Row format: memberId|memberName|timestamp */
public class FileAttendanceRepository implements AttendanceRepository {

    private final Path file;
    private final List<AttendanceRecord> records = new ArrayList<>();

    public FileAttendanceRepository(Path file) {
        this.file = file;
        for (String[] c : CsvFile.read(file)) {
            try {
                records.add(new AttendanceRecord(Integer.parseInt(c[0]), c[1], LocalDateTime.parse(c[2])));
            } catch (RuntimeException e) {
                System.err.println("Skipping unreadable attendance row: " + String.join("|", c));
            }
        }
    }

    @Override
    public List<AttendanceRecord> findAll() {
        return List.copyOf(records);
    }

    @Override
    public void add(AttendanceRecord record) {
        records.add(record);
        List<String[]> rows = new ArrayList<>();
        for (AttendanceRecord r : records) {
            rows.add(new String[]{String.valueOf(r.memberId()), r.memberName(), r.timestamp().toString()});
        }
        CsvFile.write(file, rows);
    }
}
