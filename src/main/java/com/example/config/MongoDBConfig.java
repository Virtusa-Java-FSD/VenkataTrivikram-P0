package com.example.config;

import ch.qos.logback.classic.Level;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.codecs.pojo.PojoCodecProvider;
import com.example.model.Post;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.bson.codecs.configuration.CodecRegistries.fromProviders;
import static org.bson.codecs.configuration.CodecRegistries.fromRegistries;

public class MongoDBConfig {
    private static final Logger logger = LoggerFactory.getLogger(MongoDBConfig.class);
    private static MongoClient mongoClient;
    private static MongoDatabase database;

    static {
        try {
            ((ch.qos.logback.classic.Logger) LoggerFactory.getLogger("org.mongodb.driver"))
                    .setLevel(Level.WARN);
            CodecRegistry pojoCodecRegistry = fromRegistries(
                    MongoClientSettings.getDefaultCodecRegistry(),
                    fromProviders(PojoCodecProvider.builder().automatic(true).build())
            );

            MongoClientSettings settings = MongoClientSettings.builder()
                    .applyConnectionString(new ConnectionString("mongodb://localhost:27017"))
                    .codecRegistry(pojoCodecRegistry)
                    .build();

            mongoClient = MongoClients.create(settings);
            database = mongoClient.getDatabase("social_media_app02");
            logger.info("MongoDB connected successfully to database: social_media_app02");
        } catch (Exception e) {
            logger.error("MongoDB Connection Error: " + e.getMessage(), e);
        }
    }

    public static MongoDatabase getDatabase() {
        if (database == null) {
            logger.warn("MongoDatabase instance is null. Creating new instance...");
            CodecRegistry pojoCodecRegistry = fromRegistries(
                    MongoClientSettings.getDefaultCodecRegistry(),
                    fromProviders(PojoCodecProvider.builder().automatic(true).build())
            );

            MongoClientSettings settings = MongoClientSettings.builder()
                    .applyConnectionString(new ConnectionString("mongodb://localhost:27017"))
                    .codecRegistry(pojoCodecRegistry)
                    .build();

            mongoClient = MongoClients.create(settings);
            database = mongoClient.getDatabase("social_media_app02");
        }
        return database;
    }

    public static MongoCollection<Post> getPostCollection() {
        CodecRegistry pojoCodecRegistry = fromRegistries(
                getDatabase().getCodecRegistry(),
                fromProviders(PojoCodecProvider.builder().automatic(true).build())
        );
        return getDatabase().withCodecRegistry(pojoCodecRegistry).getCollection("posts", Post.class);
    }
}