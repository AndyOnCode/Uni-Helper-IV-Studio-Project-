package ec.edu.espe.ivstudio.unihelper.model;

import java.time.LocalDate;
import java.util.List;

public record DailyBudget(
        String id,
        LocalDate date,
        SpendingTier tier,
        boolean eatAtCampus,
        boolean usesPersonalCar,
        List<String> activities,
        long totalCents
) {
}
