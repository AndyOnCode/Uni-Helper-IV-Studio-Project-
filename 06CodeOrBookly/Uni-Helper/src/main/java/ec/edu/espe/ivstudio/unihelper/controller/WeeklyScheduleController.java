package ec.edu.espe.ivstudio.unihelper.controller;

import ec.edu.espe.ivstudio.unihelper.model.MongoConnection;
import ec.edu.espe.ivstudio.unihelper.model.ScheduleBlock;
import ec.edu.espe.ivstudio.unihelper.model.WeeklySchedule;
import ec.edu.espe.ivstudio.unihelper.model.WeeklyBudget;
import ec.edu.espe.ivstudio.unihelper.utils.UserSession;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import org.bson.Document;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class WeeklyScheduleController {
    public static final String COLLECTION_NAME = "Weekly Schedule and Budget Manager";
    private static final Pattern CLASSROOM_PATTERN =
            Pattern.compile("^([ABCDGH])-?([1-4](?:0[0-9]|1[0-7]))$");

    public static boolean isValidClassroom(String classroom) {
        if (classroom == null) {
            return false;
        }
        String normalized = classroom.toUpperCase().replace("-", "").trim();
        String withHyphen = normalized.length() == 4
                ? normalized.substring(0, 1) + "-" + normalized.substring(1)
                : normalized;
        return CLASSROOM_PATTERN.matcher(withHyphen).matches();
    }

    public static String normalizeClassroom(String classroom) {
        if (!isValidClassroom(classroom)) {
            return null;
        }
        String normalized = classroom.toUpperCase().replace("-", "").trim();
        return normalized.substring(0, 1) + "-" + normalized.substring(1);
    }

    public void upsert(WeeklySchedule schedule) {
        MongoCollection<Document> collection =
                MongoConnection.getDatabase().getCollection(COLLECTION_NAME);
        String currentUsername = UserSession.getCurrentUsername();
        String user = !"guest".equalsIgnoreCase(currentUsername)
                ? currentUsername
                : schedule.getUsername();
        if (user == null || user.trim().isEmpty()) {
            user = "guest";
        }
        collection.updateOne(
                Filters.and(
                        Filters.eq("user", user),
                        Filters.eq("weekStartDate", schedule.getWeekStartDate())),
                Updates.combine(
                        Updates.set("user", user),
                        Updates.set("weekStartDate", schedule.getWeekStartDate()),
                        Updates.set("weekEndDate", schedule.getWeekEndDate()),
                        Updates.set("schedule", scheduleGroupedByDay(schedule))),
                new UpdateOptions().upsert(true));
    }

    public void deleteWeek(String username, String weekStartDate) {
        MongoConnection.getDatabase().getCollection(COLLECTION_NAME)
                .deleteOne(Filters.and(
                        Filters.eq("user", username),
                        Filters.eq("weekStartDate", weekStartDate)));
    }

    public void deleteWeek(String weekStartDate) {
        MongoConnection.getDatabase().getCollection(COLLECTION_NAME)
                .deleteOne(Filters.and(
                        Filters.eq("user", UserSession.getCurrentUsername()),
                        Filters.eq("weekStartDate", weekStartDate)));
    }

    public WeeklySchedule findByWeek(String username, String weekStartDate) {
        MongoCollection<Document> collection =
                MongoConnection.getDatabase().getCollection(COLLECTION_NAME);
        Document document = collection.find(Filters.and(
                Filters.eq("user", username),
                Filters.eq("weekStartDate", weekStartDate))).first();
        return document == null ? null : fromDocument(document);
    }

    public WeeklySchedule findByWeekStart(String weekStartDate) {
        MongoCollection<Document> collection =
                MongoConnection.getDatabase().getCollection(COLLECTION_NAME);
        Document document = collection.find(
                Filters.and(
                        Filters.eq("user", UserSession.getCurrentUsername()),
                        Filters.eq("weekStartDate", weekStartDate))).first();
        return document == null ? null : fromDocument(document);
    }

    public List<WeeklySchedule> findAll(String username) {
        MongoCollection<Document> collection =
                MongoConnection.getDatabase().getCollection(COLLECTION_NAME);
        List<WeeklySchedule> schedules = new ArrayList<>();
        for (Document document : collection.find(Filters.eq("user", username))) {
            schedules.add(fromDocument(document));
        }
        return schedules;
    }

    public List<WeeklySchedule> findAllWeeks() {
        MongoCollection<Document> collection =
                MongoConnection.getDatabase().getCollection(COLLECTION_NAME);
        List<WeeklySchedule> schedules = new ArrayList<>();
        for (Document document : collection.find(
                Filters.eq("user", UserSession.getCurrentUsername()))) {
            schedules.add(fromDocument(document));
        }
        return schedules;
    }

    public Map<String, Object> calculateSummaryMetrics(String username) {
        List<WeeklySchedule> schedules = findAll(username);
        int blockCount = 0;
        int specialCount = 0;
        int activeDays = 0;
        for (WeeklySchedule schedule : schedules) {
            blockCount += schedule.getBlocks().size();
            List<String> days = new ArrayList<>();
            for (ScheduleBlock block : schedule.getBlocks()) {
                if (!days.contains(block.getDay())) {
                    days.add(block.getDay());
                }
                if ("Exam".equals(block.getActivityType())
                        || "Laboratory".equals(block.getActivityType())
                        || "Extra Activity".equals(block.getActivityType())) {
                    specialCount++;
                }
            }
            activeDays += days.size();
        }
        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("scheduleCount", schedules.size());
        metrics.put("blockCount", blockCount);
        metrics.put("activeDays", activeDays);
        metrics.put("specialActivityCount", specialCount);
        return metrics;
    }

    private Document scheduleGroupedByDay(WeeklySchedule schedule) {
        Document grouped = new Document();
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        for (String day : days) {
            List<Document> dayBlocks = new ArrayList<>();
            for (ScheduleBlock block : schedule.getBlocks()) {
                if (day.equals(block.getDay())) {
                    dayBlocks.add(new Document("timeBlock", block.getTimeBlock())
                            .append("subject", block.getSubject())
                            .append("activityType", block.getActivityType())
                            .append("classroom", block.getClassroom())
                            .append("durationHours", block.getDurationHours()));
                }
            }
            grouped.append(day, dayBlocks);
        }
        return grouped;
    }

    private WeeklySchedule fromDocument(Document document) {
        List<ScheduleBlock> blocks = new ArrayList<>();
        Document scheduleDocument = document.get("schedule", Document.class);
        if (scheduleDocument != null) {
            String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
            for (String day : days) {
                List<Document> dayBlocks = scheduleDocument.getList(day, Document.class);
                if (dayBlocks == null) continue;
                for (Document blockDocument : dayBlocks) {
                    ScheduleBlock block = new ScheduleBlock(
                            day,
                            blockDocument.getString("timeBlock"),
                            blockDocument.getString("subject"),
                            blockDocument.getString("activityType"),
                            blockDocument.getString("classroom"));
                    Integer duration = blockDocument.getInteger("durationHours");
                    if (duration != null) block.setDurationHours(duration);
                    blocks.add(block);
                }
            }
        }
        WeeklySchedule schedule = new WeeklySchedule(
                document.getString("weekStartDate"),
                document.getString("weekEndDate"),
                document.getString("user"),
                blocks);
        Document budgetDocument = document.get("budgetManager", Document.class);
        if (budgetDocument != null) {
            WeeklyBudget budget = new WeeklyBudget();
            budget.setWeekStartDate(document.getString("weekStartDate"));
            budget.setWeekEndDate(document.getString("weekEndDate"));
            budget.setUsername(document.getString("user"));
            budget.setStartingBudget(getDouble(budgetDocument, "weeklyAmount"));
            budget.setTransportMode(budgetDocument.getString("transportType"));
            budget.setTransportCost(getDouble(budgetDocument, "transportCost"));
            budget.setLunchMode(budgetDocument.getString("lunchType"));
            budget.setLunchCost(getDouble(budgetDocument, "lunchCost"));
            budget.setBudgetMode(budgetDocument.getString("budgetAssistant"));
            budget.setActiveDays(getInt(budgetDocument, "activeDays"));
            budget.setBudgetAssistantExpense(getDouble(budgetDocument,
                    "budgetAssistantExpense"));
            budget.setTotalExpenses(getDouble(budgetDocument, "totalExpenses",
                    getDouble(budgetDocument, "totalDiscountsAndExpenses")));
            budget.setWeeklySavings(getDouble(budgetDocument, "weeklySavings",
                    getDouble(budgetDocument, "remainingBalance")));
            budget.setNetRemainingBalance(budget.getWeeklySavings());
            Document discounts = budgetDocument.get("discounts", Document.class);
            if (discounts != null) {
                budget.setExamCount(getInt(discounts, "examCount"));
                budget.setExamDeduction(getDouble(discounts, "examTotalDiscount"));
                budget.setLaboratoryCount(getInt(discounts, "labCount"));
                budget.setLaboratoryDeduction(getDouble(discounts, "labTotalDiscount"));
                budget.setExtraActivityCount(getInt(discounts, "extraActivityCount"));
                budget.setExtraActivityDeduction(getDouble(discounts,
                        "extraActivityTotalDiscount"));
            }
            schedule.setBudget(budget);
        }
        return schedule;
    }
    
    private double getDouble(Document document, String key) {
        Number value = document.get(key, Number.class);
        return value == null ? 0.0 : value.doubleValue();
    }

    private double getDouble(Document document, String key, double fallback) {
        Number value = document.get(key, Number.class);
        return value == null ? fallback : value.doubleValue();
    }

    private int getInt(Document document, String key) {
        Number value = document.get(key, Number.class);
        return value == null ? 0 : value.intValue();
    }
}
