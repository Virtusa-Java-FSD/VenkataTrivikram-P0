package com.example.model;

import org.bson.types.ObjectId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

public class Post {
    private ObjectId id;

    private int postId;
    private String content;
    private Date postedAt;
    private List<Like> likes;
    private List<Comment> comments;

    public Post() {
        this.likes = new ArrayList<>();
        this.comments = new ArrayList<>();
    }

    public Post(int postId, String content, Date postedAt) {
        this.postId = postId;
        this.content = content;
        this.postedAt = postedAt;
        this.likes = new ArrayList<>();
        this.comments = new ArrayList<>();
    }

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public int getPostId() { return postId; }
    public void setPostId(int postId) { this.postId = postId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Date getPostedAt() { return postedAt; }
    public void setPostedAt(Date postedAt) { this.postedAt = postedAt; }

    public List<Like> getLikes() { return likes; }
    public void setLikes(List<Like> likes) { this.likes = likes == null ? new ArrayList<>() : likes; }

    public List<Comment> getComments() { return comments; }
    public void setComments(List<Comment> comments) { this.comments = comments == null ? new ArrayList<>() : comments; }

    public boolean addLike(Like like) {
        for (Like l : likes) {
            if (Objects.equals(l.getUsername(), like.getUsername())) return false;
        }
        likes.add(like);
        return true;
    }

    public void addComment(Comment comment) {
        comments.add(comment);
    }

    @Override
    public String toString() {
        return "\nPost{" +
                "id=" + id +
                ", postId=" + postId +
                ", content='" + content + '\'' +
                ", postedAt=" + postedAt +
                ", likes=" + (likes == null ? 0 : likes.size()) +
                ", comments=" + (comments == null ? 0 : comments.size()) +
                '}';
    }
}