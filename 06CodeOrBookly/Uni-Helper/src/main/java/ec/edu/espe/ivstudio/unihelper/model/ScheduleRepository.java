package ec.edu.espe.ivstudio.unihelper.model;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

public class ScheduleRepository {

    private final MongoCollection<Document> schedules;

    public ScheduleRepository() {
        this.schedules = MongoConnection.getDatabase().getCollection("schedules");
    }

    public void insert(String username, ScheduleEntry entry) {
        Document document = new Document("username", username)
                .append("weekStart", entry.weekStart().toString())
                .append("day", entry.day().name())
                .append("timeBlock", entry.timeBlock())
                .append("activityType", entry.activityType())
                .append("subject", entry.subject())
                .append("classroom", entry.classroom());
        schedules.insertOne(document);
    }

    public List<ScheduleEntry> findByWeek(String username, LocalDate weekStart) {
        List<ScheduleEntry> entries = new ArrayList<>();
        for (Document document : schedules.find(weekFilter(username, weekStart))) {
            entries.add(toEntry(document));
        }
        return entries;
    }

    public boolean update(String username, ScheduleEntry entry) {
        Bson changes = Updates.combine(
                Updates.set("weekStart", entry.weekStart().toString()),
                Updates.set("day", entry.day().name()),
                Updates.set("timeBlock", entry.timeBlock()),
                Updates.set("activityType", entry.activityType()),
                Updates.set("subject", entry.subject()),
                Updates.set("classroom", entry.classroom())
        );
        return schedules.updateOne(idFilter(username, entry.id()), changes).getMatchedCount() > 0;
    }

    public boolean delete(String username, String id) {
        return schedules.deleteOne(idFilter(username, id)).getDeletedCount() > 0;
    }

    public long deleteWeek(String username, LocalDate weekStart) {
        return schedules.deleteMany(weekFilter(username, weekStart)).getDeletedCount();
    }

    private Bson weekFilter(String username, LocalDate weekStart) {
        return Filters.and(
                Filters.eq("username", username),
                Filters.eq("weekStart", weekStart.toString())
        );
    }

    private Bson idFilter(String username, String id) {
        return Filters.and(
                Filters.eq("username", username),
                Filters.eq("_id", new ObjectId(id))
        );
    }

    private ScheduleEntry toEntry(Document document) {
        return new ScheduleEntry(
                document.getObjectId("_id").toHexString(),
                LocalDate.parse(document.getString("weekStart")),
                DayOfWeek.valueOf(document.getString("day")),
                document.getString("timeBlock"),
                document.getString("activityType"),
                document.getString("subject"),
                document.getString("classroom")
        );
    }
}
