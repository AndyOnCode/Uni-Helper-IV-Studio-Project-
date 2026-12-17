package ec.edu.espe.ivstudio.unihelper.controller;

import ec.edu.espe.ivstudio.unihelper.model.BudgetRepository;
import ec.edu.espe.ivstudio.unihelper.model.BudgetService;
import ec.edu.espe.ivstudio.unihelper.model.DailyBudget;
import ec.edu.espe.ivstudio.unihelper.model.MongoConnection;
import ec.edu.espe.ivstudio.unihelper.model.SpendingTier;
import java.time.LocalDate;
import java.util.List;

public class BudgetController {

    private final BudgetRepository repository;
    private final BudgetService budgetService;
    private final ScheduleController scheduleController;

    public BudgetController() {
        this.repository = new BudgetRepository();
        this.budgetService = new BudgetService();
        this.scheduleController = new ScheduleController();
    }

    public List<DailyBudget> getBudgets() {
        return repository.findAll(MongoConnection.currentUser);
    }

    public DailyBudget createBudget(LocalDate date, SpendingTier tier, boolean eatAtCampus, boolean usesPersonalCar) {
        DailyBudget budget = calculate(null, date, tier, eatAtCampus, usesPersonalCar);
        repository.insert(MongoConnection.currentUser, budget);
        return budget;
    }

    public DailyBudget updateBudget(String id, LocalDate date, SpendingTier tier,
            boolean eatAtCampus, boolean usesPersonalCar) {
        DailyBudget budget = calculate(id, date, tier, eatAtCampus, usesPersonalCar);
        if (!repository.update(MongoConnection.currentUser, budget)) {
            throw new IllegalStateException("The budget no longer exists.");
        }
        return budget;
    }

    public void deleteBudget(String id) {
        if (!repository.delete(MongoConnection.currentUser, id)) {
            throw new IllegalStateException("The budget no longer exists.");
        }
    }

    private DailyBudget calculate(String id, LocalDate date, SpendingTier tier,
            boolean eatAtCampus, boolean usesPersonalCar) {
        if (date == null) {
            throw new IllegalArgumentException("Please select a valid date.");
        }
        boolean duplicated = getBudgets().stream()
                .anyMatch(other -> other.date().equals(date) && !other.id().equals(id));
        if (duplicated) {
            throw new IllegalStateException("There is already a budget for " + date + ". Select it and use Update.");
        }
        List<String> activities = scheduleController.getActivitiesForDate(date);
        long totalCents = budgetService.calculateDailyBudget(tier, eatAtCampus, usesPersonalCar, activities);
        return new DailyBudget(id, date, tier, eatAtCampus, usesPersonalCar, activities, totalCents);
    }
}
