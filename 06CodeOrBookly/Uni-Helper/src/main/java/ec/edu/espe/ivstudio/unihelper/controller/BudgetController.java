package ec.edu.espe.ivstudio.unihelper.controller;

import ec.edu.espe.ivstudio.unihelper.model.MongoConnection;
import ec.edu.espe.ivstudio.unihelper.model.ScheduleBlock;
import ec.edu.espe.ivstudio.unihelper.model.WeeklyBudget;
import ec.edu.espe.ivstudio.unihelper.model.WeeklySchedule;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import ec.edu.espe.ivstudio.unihelper.utils.UserSession;

public class BudgetController {
    public static final String COLLECTION_NAME = "Weekly Schedule and Budget Manager";
    public static final double BUS_DAILY_COST = 1.00;
    public static final double PRIVATE_CAR_DAILY_COST = 3.00;
    public static final double UNIVERSITY_LUNCH_DAILY_COST = 2.50;
    public static final double HOME_LUNCH_DAILY_COST = 0.00;
    public static final double EXAM_DEDUCTION = 0.10;
    public static final double LABORATORY_DEDUCTION = 0.25;
    public static final double EXTRA_ACTIVITY_DEDUCTION = 0.00;
    public static final double SAVE_ASSISTANT_EXPENSE = 0.00;
    public static final double SOCIAL_ASSISTANT_EXPENSE = 2.50;
    public static final double RECOMMENDED_ASSISTANT_EXPENSE = 4.00;

    public WeeklyBudget calculate(WeeklySchedule schedule, double startingBudget,
            boolean publicBus, boolean eatAtUniversity, String budgetMode) {
        int activeCampusDays = countActiveCampusDays(schedule);
        double transportCost = activeCampusDays * (publicBus ? BUS_DAILY_COST : PRIVATE_CAR_DAILY_COST);
        double lunchCost = activeCampusDays * (eatAtUniversity
                ? UNIVERSITY_LUNCH_DAILY_COST : HOME_LUNCH_DAILY_COST);

        int examCount = 0;
        int laboratoryCount = 0;
        int extraCount = 0;
        for (ScheduleBlock block : schedule.getBlocks()) {
            if ("Exam".equals(block.getActivityType())) {
                examCount++;
            } else if ("Laboratory".equals(block.getActivityType())) {
                laboratoryCount++;
            } else if ("Extra Activity".equals(block.getActivityType())) {
                extraCount++;
            }
        }

        double examDeduction = examCount * EXAM_DEDUCTION;
        double laboratoryDeduction = laboratoryCount * LABORATORY_DEDUCTION;
        double extraDeduction = extraCount * EXTRA_ACTIVITY_DEDUCTION;
        double budgetAssistantExpense;
        if ("Social".equals(budgetMode)) {
            budgetAssistantExpense = SOCIAL_ASSISTANT_EXPENSE;
        } else if ("Recommended".equals(budgetMode)) {
            budgetAssistantExpense = RECOMMENDED_ASSISTANT_EXPENSE;
        } else {
            budgetAssistantExpense = SAVE_ASSISTANT_EXPENSE;
        }
        double totalExpenses = transportCost + lunchCost + examDeduction
                + laboratoryDeduction + extraDeduction + budgetAssistantExpense;
        double weeklySavings = startingBudget - totalExpenses;

        WeeklyBudget budget = new WeeklyBudget();
        budget.setWeekStartDate(schedule.getWeekStartDate());
        budget.setWeekEndDate(schedule.getWeekEndDate());
        budget.setUsername(schedule.getUsername());
        budget.setStartingBudget(startingBudget);
        budget.setTransportMode(publicBus ? "Public Bus" : "Private Car");
        budget.setLunchMode(eatAtUniversity ? "At University" : "At Home");
        budget.setBudgetMode(budgetMode);
        budget.setTransportCost(transportCost);
        budget.setLunchCost(lunchCost);
        budget.setExamDeduction(examDeduction);
        budget.setLaboratoryDeduction(laboratoryDeduction);
        budget.setExtraActivityDeduction(extraDeduction);
        budget.setBudgetAssistantExpense(budgetAssistantExpense);
        budget.setNetRemainingBalance(weeklySavings);
        budget.setWeeklySavings(weeklySavings);
        budget.setActiveDays(activeCampusDays);
        budget.setExamCount(examCount);
        budget.setLaboratoryCount(laboratoryCount);
        budget.setTotalExpenses(totalExpenses);
        budget.setExtraActivityCount(extraCount);
        return budget;
    }

    public int countActiveCampusDays(WeeklySchedule schedule) {
        java.util.Set<String> activeDays = new java.util.HashSet<>();
        for (ScheduleBlock block : schedule.getBlocks()) {
            if (block != null && block.getDay() != null
                    && !"".equals(block.getDay().trim())) {
                activeDays.add(block.getDay());
            }
        }
        return activeDays.size();
    }

    public int countSpecialActivities(WeeklySchedule schedule) {
        int count = 0;
        for (ScheduleBlock block : schedule.getBlocks()) {
            if ("Exam".equals(block.getActivityType())
                    || "Laboratory".equals(block.getActivityType())
                    || "Extra Activity".equals(block.getActivityType())) {
                count++;
            }
        }
        return count;
    }

    public void upsert(WeeklyBudget budget) {
        MongoCollection<Document> collection =
                MongoConnection.getDatabase().getCollection(COLLECTION_NAME);
        Document budgetDocument = toDocument(budget);
        String currentUsername = UserSession.getCurrentUsername();
        String user = !"guest".equalsIgnoreCase(currentUsername)
                ? currentUsername : budget.getUsername();
        if (user == null || user.trim().isEmpty()) user = "guest";
        collection.updateOne(
                Filters.and(
                        Filters.eq("user", user),
                        Filters.eq("weekStartDate", budget.getWeekStartDate())),
                Updates.combine(
                        Updates.set("user", user),
                        Updates.set("weekStartDate", budget.getWeekStartDate()),
                        Updates.set("weekEndDate", budget.getWeekEndDate()),
                        Updates.set("budgetManager", budgetDocument)),
                new UpdateOptions().upsert(true));
    }

    public WeeklyBudget findByWeek(String username, String weekStartDate) {
        MongoCollection<Document> collection =
                MongoConnection.getDatabase().getCollection(COLLECTION_NAME);
        Document document = collection.find(Filters.and(
                Filters.eq("user", username),
                Filters.eq("weekStartDate", weekStartDate))).first();
        return document == null ? null : fromDocument(document);
    }

    public WeeklyBudget findByWeekStart(String weekStartDate) {
        MongoCollection<Document> collection =
                MongoConnection.getDatabase().getCollection(COLLECTION_NAME);
        Document document = collection.find(
                Filters.and(
                        Filters.eq("user", UserSession.getCurrentUsername()),
                        Filters.eq("weekStartDate", weekStartDate))).first();
        return document == null ? null : fromDocument(document);
    }

    private Document toDocument(WeeklyBudget budget) {
        int extraCount = budget.getExtraActivityCount();
        Document discounts = new Document("examCount", budget.getExamCount())
                .append("examUnitCost", BudgetController.EXAM_DEDUCTION)
                .append("examTotalDiscount", budget.getExamDeduction())
                .append("labCount", budget.getLaboratoryCount())
                .append("labUnitCost", BudgetController.LABORATORY_DEDUCTION)
                .append("labTotalDiscount", budget.getLaboratoryDeduction())
                .append("extraActivityCount", extraCount)
                .append("extraActivityTotalDiscount", budget.getExtraActivityDeduction());
        return new Document("configured", true)
                .append("budgetAssistant", budget.getBudgetMode())
                .append("weeklyAmount", budget.getStartingBudget())
                .append("activeDays", budget.getActiveDays())
                .append("transportType", budget.getTransportMode())
                .append("transportCost", budget.getTransportCost())
                .append("lunchType", budget.getLunchMode())
                .append("lunchCost", budget.getLunchCost())
                .append("discounts", discounts)
                .append("budgetAssistantExpense", budget.getBudgetAssistantExpense())
                .append("totalExpenses", budget.getTotalExpenses())
                .append("totalDiscountsAndExpenses", budget.getTotalExpenses())
                .append("weeklySavings", budget.getWeeklySavings())
                .append("remainingBalance", budget.getWeeklySavings());
    }

    private WeeklyBudget fromDocument(Document document) {
        WeeklyBudget budget = new WeeklyBudget();
        budget.setWeekStartDate(document.getString("weekStartDate"));
        budget.setWeekEndDate(document.getString("weekEndDate"));
        Document data = document.get("budgetManager", Document.class);
        if (data != null) {
            budget.setStartingBudget(getDouble(data, "weeklyAmount",
                    getDouble(data, "baseBudget")));
            budget.setTransportMode(data.getString("transportType"));
            budget.setTransportCost(getDouble(data, "transportCost"));
            budget.setLunchMode(data.getString("lunchType"));
            budget.setLunchCost(getDouble(data, "lunchCost"));
            String assistant = data.getString("budgetAssistant");
            budget.setBudgetMode(assistant != null
                    ? assistant
                    : data.getString("budgetMode"));
            Document discounts = data.get("discounts", Document.class);
            if (discounts != null) {
                budget.setExamCount(getInt(discounts, "examCount"));
                budget.setExamDeduction(getDouble(discounts, "examTotalDiscount"));
                budget.setLaboratoryCount(getInt(discounts, "labCount"));
                budget.setLaboratoryDeduction(getDouble(discounts, "labTotalDiscount"));
                budget.setExtraActivityCount(getInt(discounts, "extraActivityCount"));
                budget.setExtraActivityDeduction(getDouble(discounts,
                        "extraActivityTotalDiscount"));
            }
            budget.setActiveDays(getInt(data, "activeDays"));
            budget.setBudgetAssistantExpense(getDouble(data,
                    "budgetAssistantExpense"));
            budget.setTotalExpenses(getDouble(data, "totalExpenses",
                    getDouble(data, "totalDiscountsAndExpenses")));
            budget.setWeeklySavings(getDouble(data, "weeklySavings",
                    getDouble(data, "remainingBalance")));
            budget.setNetRemainingBalance(budget.getWeeklySavings());
        }
        return budget;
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
