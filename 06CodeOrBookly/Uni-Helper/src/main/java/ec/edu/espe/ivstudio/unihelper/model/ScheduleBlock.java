package ec.edu.espe.ivstudio.unihelper.model;

public class ScheduleBlock {
    private String day;
    private String timeBlock;
    private String subject;
    private String activityType;
    private String classroom;
    private int durationHours = 2;

    public ScheduleBlock() {
    }

    public ScheduleBlock(String day, String timeBlock, String subject, String activityType, String classroom) {
        this.day = day;
        this.timeBlock = timeBlock;
        this.subject = subject;
        this.activityType = activityType;
        this.classroom = classroom;
    }

    public String getDay() { return day; }
    public String getTimeBlock() { return timeBlock; }
    public String getSubject() { return subject; }
    public String getActivityType() { return activityType; }
    public String getClassroom() { return classroom; }
    public int getDurationHours() { return durationHours; }

    public void setDay(String day) { this.day = day; }
    public void setTimeBlock(String timeBlock) { this.timeBlock = timeBlock; }
    public void setSubject(String subject) { this.subject = subject; }
    public void setActivityType(String activityType) { this.activityType = activityType; }
    public void setClassroom(String classroom) { this.classroom = classroom; }
    public void setDurationHours(int durationHours) { this.durationHours = durationHours; }
}
