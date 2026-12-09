package ec.edu.espe.ivstudio.unihelper.model;

public class WeeklyBudget {
    private String weekStartDate;
    private String weekEndDate;
    private String username;
    private double startingBudget;
    private String transportMode;
    private String lunchMode;
    private String budgetMode;
    private double transportCost;
    private double lunchCost;
    private double examDeduction;
    private double laboratoryDeduction;
    private double extraActivityDeduction;
    private double socialAllocation;
    private double savingsAllocation;
    private double netRemainingBalance;
    private int activeDays;
    private int examCount;
    private int laboratoryCount;
    private double totalExpenses;
    private int extraActivityCount;
    private double assistantExpense;
    private double weeklySavings;

    public WeeklyBudget() {
    }

    public String getWeekStartDate() { return weekStartDate; }
    public String getWeekEndDate() { return weekEndDate; }
    public String getUsername() { return username; }
    public double getStartingBudget() { return startingBudget; }
    public String getTransportMode() { return transportMode; }
    public String getLunchMode() { return lunchMode; }
    public String getBudgetMode() { return budgetMode; }
    public double getTransportCost() { return transportCost; }
    public double getLunchCost() { return lunchCost; }
    public double getExamDeduction() { return examDeduction; }
    public double getLaboratoryDeduction() { return laboratoryDeduction; }
    public double getExtraActivityDeduction() { return extraActivityDeduction; }
    public double getSocialAllocation() { return socialAllocation; }
    public double getSavingsAllocation() { return savingsAllocation; }
    public double getNetRemainingBalance() { return netRemainingBalance; }
    public int getActiveDays() { return activeDays; }
    public int getExamCount() { return examCount; }
    public int getLaboratoryCount() { return laboratoryCount; }
    public double getTotalExpenses() { return totalExpenses; }
    public int getExtraActivityCount() { return extraActivityCount; }
    public double getAssistantExpense() { return assistantExpense; }
    public double getBudgetAssistantExpense() { return assistantExpense; }
    public double getWeeklySavings() { return weeklySavings; }

    public void setWeekStartDate(String weekStartDate) { this.weekStartDate = weekStartDate; }
    public void setWeekEndDate(String weekEndDate) { this.weekEndDate = weekEndDate; }
    public void setUsername(String username) { this.username = username; }
    public void setStartingBudget(double startingBudget) { this.startingBudget = startingBudget; }
    public void setTransportMode(String transportMode) { this.transportMode = transportMode; }
    public void setLunchMode(String lunchMode) { this.lunchMode = lunchMode; }
    public void setBudgetMode(String budgetMode) { this.budgetMode = budgetMode; }
    public void setTransportCost(double transportCost) { this.transportCost = transportCost; }
    public void setLunchCost(double lunchCost) { this.lunchCost = lunchCost; }
    public void setExamDeduction(double examDeduction) { this.examDeduction = examDeduction; }
    public void setLaboratoryDeduction(double laboratoryDeduction) { this.laboratoryDeduction = laboratoryDeduction; }
    public void setExtraActivityDeduction(double extraActivityDeduction) { this.extraActivityDeduction = extraActivityDeduction; }
    public void setSocialAllocation(double socialAllocation) { this.socialAllocation = socialAllocation; }
    public void setSavingsAllocation(double savingsAllocation) { this.savingsAllocation = savingsAllocation; }
    public void setNetRemainingBalance(double netRemainingBalance) { this.netRemainingBalance = netRemainingBalance; }
    public void setActiveDays(int activeDays) { this.activeDays = activeDays; }
    public void setExamCount(int examCount) { this.examCount = examCount; }
    public void setLaboratoryCount(int laboratoryCount) { this.laboratoryCount = laboratoryCount; }
    public void setTotalExpenses(double totalExpenses) { this.totalExpenses = totalExpenses; }
    public void setExtraActivityCount(int extraActivityCount) { this.extraActivityCount = extraActivityCount; }
    public void setAssistantExpense(double assistantExpense) { this.assistantExpense = assistantExpense; }
    public void setBudgetAssistantExpense(double budgetAssistantExpense) { this.assistantExpense = budgetAssistantExpense; }
    public void setWeeklySavings(double weeklySavings) { this.weeklySavings = weeklySavings; }
}
