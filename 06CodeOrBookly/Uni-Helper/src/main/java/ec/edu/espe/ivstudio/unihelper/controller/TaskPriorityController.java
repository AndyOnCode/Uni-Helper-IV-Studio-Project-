/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ivstudio.unihelper.controller;
import ec.edu.espe.ivstudio.unihelper.model.PriorityLevel;
import ec.edu.espe.ivstudio.unihelper.model.Task;
import ec.edu.espe.ivstudio.unihelper.model.TaskStatus;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author Andy Tiban, IV Studio, @ESPE
 */
public class TaskPriorityController {

    private static final double HOURS_WEIGHT = 4.0;
    private static final double OVERDUE_BASE_SCORE = 100.0;
    private static final double OVERDUE_DAILY_PENALTY = 5.0;


    public double calculateUrgencyScore(Task task) {
        if (task.getStatus() == TaskStatus.COMPLETED) {
            return -1.0;
        }

        long daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), task.getDueDate());
        double effortBonus = task.getEstimatedHours() * HOURS_WEIGHT;

        if (daysRemaining < 0) {
            return OVERDUE_BASE_SCORE + (Math.abs(daysRemaining) * OVERDUE_DAILY_PENALTY) + effortBonus;
        }

        return (100.0 / (daysRemaining + 1)) + effortBonus;
    }


    public PriorityLevel classifyPriority(Task task) {
        if (task.getStatus() == TaskStatus.COMPLETED) {
            return PriorityLevel.COMPLETED;
        }

        double score = calculateUrgencyScore(task);
        if (score >= 90.0) {
            return PriorityLevel.CRITICAL;
        } else if (score >= 55.0) {
            return PriorityLevel.HIGH;
        } else if (score >= 30.0) {
            return PriorityLevel.MEDIUM;
        } else {
            return PriorityLevel.LOW;
        }
    }

    public List<Task> sortTasksByUrgency(List<Task> tasks) {
        return tasks.stream()
                .sorted(Comparator.comparingDouble(this::calculateUrgencyScore).reversed())
                .collect(Collectors.toList());
    }

  
    public double calculateRequiredDailyHours(Task task) {
        if (task.getStatus() == TaskStatus.COMPLETED) {
            return 0.0;
        }
        long daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), task.getDueDate());
        if (daysRemaining <= 0) {
            return task.getEstimatedHours(); // Debe hacerla hoy mismo
        }
        return (double) task.getEstimatedHours() / daysRemaining;
    }
}
