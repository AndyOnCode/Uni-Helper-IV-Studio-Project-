package ec.edu.espe.ivstudio.unihelper.controller;

import ec.edu.espe.ivstudio.unihelper.model.MongoConnection;
import ec.edu.espe.ivstudio.unihelper.model.RoomIdentifier;
import ec.edu.espe.ivstudio.unihelper.model.ScheduleEntry;
import ec.edu.espe.ivstudio.unihelper.model.ScheduleRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

public class ScheduleController {

    private static final String EXTRA_ACTIVITY = "Extra Activity";

    private final ScheduleRepository repository;

    public ScheduleController() {
        this.repository = new ScheduleRepository();
    }

    public static LocalDate startOfWeek(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    public List<ScheduleEntry> getWeek(LocalDate weekStart) {
        return repository.findByWeek(MongoConnection.currentUser, weekStart);
    }

    public List<String> getActivitiesForDate(LocalDate date) {
        return getWeek(startOfWeek(date)).stream()
                .filter(entry -> entry.day() == date.getDayOfWeek())
                .map(ScheduleEntry::activityType)
                .distinct()
                .toList();
    }

    public void addEntry(ScheduleEntry entry) {
        ScheduleEntry validEntry = validate(entry);
        repository.insert(MongoConnection.currentUser, validEntry);
    }

    public void updateEntry(ScheduleEntry original, ScheduleEntry modified) {
        rejectPastDate(original.date());
        ScheduleEntry validEntry = validate(modified);
        if (!repository.update(MongoConnection.currentUser, validEntry)) {
            throw new IllegalStateException("The schedule block no longer exists.");
        }
    }

    public void deleteEntry(String id) {
        if (!repository.delete(MongoConnection.currentUser, id)) {
            throw new IllegalStateException("The schedule block no longer exists.");
        }
    }

    public long clearWeek(LocalDate weekStart) {
        return repository.deleteWeek(MongoConnection.currentUser, weekStart);
    }

    private ScheduleEntry validate(ScheduleEntry entry) {
        if (entry.subject().isBlank()) {
            throw new IllegalArgumentException("Please enter the subject.");
        }
        rejectPastDate(entry.date());
        String classroom = normalizeClassroom(entry.classroom(), entry.activityType());
        boolean occupied = getWeek(entry.weekStart()).stream()
                .anyMatch(other -> other.day() == entry.day()
                        && other.timeBlock().equals(entry.timeBlock())
                        && !other.id().equals(entry.id()));
        if (occupied) {
            throw new IllegalStateException("There is already an activity in that day and time block.");
        }
        return new ScheduleEntry(entry.id(), entry.weekStart(), entry.day(), entry.timeBlock(),
                entry.activityType(), entry.subject().trim(), classroom);
    }

    private void rejectPastDate(LocalDate date) {
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalStateException("Schedules for past days cannot be added or edited (" + date + ").");
        }
    }

    private String normalizeClassroom(String classroom, String activityType) {
        String value = classroom.trim();
        if (value.isEmpty() && EXTRA_ACTIVITY.equals(activityType)) {
            return "";
        }
        if (value.length() < 2) {
            throw new IllegalArgumentException("Enter the classroom as block and room, for example A-101.");
        }
        String block = value.substring(0, 1);
        String room = value.substring(1).replaceFirst("^\\s*-?\\s*", "");
        return new RoomIdentifier(block, room).formatted();
    }
}
