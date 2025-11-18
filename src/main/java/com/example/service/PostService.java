package com.example.service;


import com.example.dao.PostDao;
import com.example.model.Comment;
import com.example.model.Like;
import com.example.model.Post;

import java.util.List;

public class PostService {
    private final PostDao postDao;

    public PostService(PostDao postDao) {
        this.postDao = postDao;
    }

    public void createPost(Post post) {
        postDao.insert(post);
    }

    public List<Post> getAllPosts() {
        return postDao.findAll();
    }

    public boolean likePost(int postId, String username) {
        Post post = postDao.findByPostId(postId);
        if (post == null) return false;

        boolean added = post.addLike(new Like(postId, username));
        if (added) {
            postDao.update(post);
        }
        return added;
    }

    public void commentPost(int postId, String username, String commentText) {
        Post post = postDao.findByPostId(postId);
        if (post == null) return;

        post.addComment(new Comment(postId, username, commentText));
        postDao.update(post);
    }
}