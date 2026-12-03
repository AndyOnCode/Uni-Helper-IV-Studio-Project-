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
    public static String currentUser = "";

    public static MongoDatabase getDatabase() {
        MongoClient mongoClient = MongoClients.create(CONNECTION_STRING);
        return mongoClient.getDatabase(DATABASE_NAME);
    }
    
    public static String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }   
}
