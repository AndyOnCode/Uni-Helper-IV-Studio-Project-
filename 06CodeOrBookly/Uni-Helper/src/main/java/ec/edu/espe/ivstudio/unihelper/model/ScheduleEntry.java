package ec.edu.espe.ivstudio.unihelper.model;

import java.time.DayOfWeek;
import java.time.LocalDate;

public record ScheduleEntry(
        String id,
        LocalDate weekStart,
        DayOfWeek day,
        String timeBlock,
        String activityType,
        String subject,
        String classroom
) {

    public LocalDate date() {
        return weekStart.with(day);
    }
}
