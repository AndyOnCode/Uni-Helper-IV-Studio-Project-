package ec.edu.espe.ivstudio.unihelper.model;

import java.util.ArrayList;
import java.util.List;

public class WeeklySchedule {
    private String weekStartDate;
    private String weekEndDate;
    private String username;
    private List<ScheduleBlock> blocks = new ArrayList<>();
    private WeeklyBudget budget;

    public WeeklySchedule() {
    }

    public WeeklySchedule(String weekStartDate, String weekEndDate, String username, List<ScheduleBlock> blocks) {
        this.weekStartDate = weekStartDate;
        this.weekEndDate = weekEndDate;
        this.username = username;
        this.blocks = blocks == null ? new ArrayList<>() : new ArrayList<>(blocks);
    }

    public String getWeekStartDate() { return weekStartDate; }
    public String getWeekEndDate() { return weekEndDate; }
    public String getUsername() { return username; }
    public List<ScheduleBlock> getBlocks() { return blocks; }
    public WeeklyBudget getBudget() { return budget; }

    public void setWeekStartDate(String weekStartDate) { this.weekStartDate = weekStartDate; }
    public void setWeekEndDate(String weekEndDate) { this.weekEndDate = weekEndDate; }
    public void setUsername(String username) { this.username = username; }
    public void setBlocks(List<ScheduleBlock> blocks) {
        this.blocks = blocks == null ? new ArrayList<>() : new ArrayList<>(blocks);
    }
    public void setBudget(WeeklyBudget budget) { this.budget = budget; }
}
