package ec.edu.espe.ivstudio.unihelper.model;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

public class BudgetRepository {

    private final MongoCollection<Document> budgets;

    public BudgetRepository() {
        this.budgets = MongoConnection.getDatabase().getCollection("budgets");
    }

    public void insert(String username, DailyBudget budget) {
        Document document = new Document("username", username)
                .append("date", budget.date().toString())
                .append("tier", budget.tier().name())
                .append("eatAtCampus", budget.eatAtCampus())
                .append("usesPersonalCar", budget.usesPersonalCar())
                .append("activities", budget.activities())
                .append("totalCents", budget.totalCents());
        budgets.insertOne(document);
    }

    public List<DailyBudget> findAll(String username) {
        List<DailyBudget> result = new ArrayList<>();
        for (Document document : budgets.find(Filters.eq("username", username)).sort(Sorts.ascending("date"))) {
            result.add(toBudget(document));
        }
        return result;
    }

    public boolean update(String username, DailyBudget budget) {
        Bson changes = Updates.combine(
                Updates.set("date", budget.date().toString()),
                Updates.set("tier", budget.tier().name()),
                Updates.set("eatAtCampus", budget.eatAtCampus()),
                Updates.set("usesPersonalCar", budget.usesPersonalCar()),
                Updates.set("activities", budget.activities()),
                Updates.set("totalCents", budget.totalCents())
        );
        return budgets.updateOne(idFilter(username, budget.id()), changes).getMatchedCount() > 0;
    }

    public boolean delete(String username, String id) {
        return budgets.deleteOne(idFilter(username, id)).getDeletedCount() > 0;
    }

    private Bson idFilter(String username, String id) {
        return Filters.and(
                Filters.eq("username", username),
                Filters.eq("_id", new ObjectId(id))
        );
    }

    private DailyBudget toBudget(Document document) {
        return new DailyBudget(
                document.getObjectId("_id").toHexString(),
                LocalDate.parse(document.getString("date")),
                SpendingTier.valueOf(document.getString("tier")),
                document.getBoolean("eatAtCampus"),
                document.getBoolean("usesPersonalCar"),
                document.getList("activities", String.class),
                document.getLong("totalCents")
        );
    }
}
