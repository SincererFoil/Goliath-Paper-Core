package ch.mcserver.goliathPaperCore.common.database.mongodb;

import com.mongodb.client.MongoCollection;
import org.bson.Document;

import java.util.UUID;

public class ErrorLogRepository {

    private final MongoCollection<Document> collection;

    public ErrorLogRepository(MongoCollection<Document> collection) {
        this.collection = collection;
    }

    public void save(String playerUuid, String username, String message, String exception, String errorCode, long createdAt) {

        Document document = new Document()
                .append("playerUuid", playerUuid)
                .append("username", username)
                .append("message", message)
                .append("exception", exception)
                .append("errorCode", errorCode)
                .append("createdAt", createdAt);

        collection.insertOne(document);

    }
}
