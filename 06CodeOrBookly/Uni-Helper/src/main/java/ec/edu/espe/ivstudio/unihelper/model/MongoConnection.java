package ec.edu.espe.ivstudio.unihelper.model;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
/**
 *
 * @author Nohemi Tocagon, IV Studio, @ESPE
 */
public class MongoConnection {
    private static final String CONNECTION_STRING = "mongodb+srv://tpnn00_db_user:gq5TcVM2bXXy8VIz@cluster0.ked2pe7.mongodb.net/";
    private static final String DATABASE_NAME = "UniHelperDB";

    public static MongoDatabase getDatabase() {
        MongoClient mongoClient = MongoClients.create(CONNECTION_STRING);
        return mongoClient.getDatabase(DATABASE_NAME);
    }
}
