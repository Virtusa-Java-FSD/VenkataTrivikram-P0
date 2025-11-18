package com.example.dao;

import com.mongodb.client.MongoCollection;

import static com.mongodb.client.model.Filters.eq;

import com.example.model.Post;

import java.util.ArrayList;
import java.util.List;

public class PostDao {
    private final MongoCollection<Post> collection;

    public PostDao(MongoCollection<Post> collection) {
        this.collection = collection;
    }

    public void insert(Post post) {
        collection.insertOne(post);
    }

    public List<Post> findAll() {
        return collection.find().into(new ArrayList<>());
    }

    public Post findByPostId(int postId) {
        return collection.find(eq("postId", postId)).first();
    }

    public void update(Post post) {
        collection.replaceOne(eq("postId", post.getPostId()), post);
    }
}