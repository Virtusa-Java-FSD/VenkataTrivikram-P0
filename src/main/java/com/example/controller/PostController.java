package com.example.controller;

import com.example.model.Post;
import com.example.model.User;
import com.example.service.PostService;

import java.util.Date;
import java.util.List;
import java.util.Scanner;

public class PostController {

    private final PostService postService;
    private final Scanner scanner;

    public PostController(PostService postService) {
        this.postService = postService;
        this.scanner = new Scanner(System.in);
    }

    public void start(User loggedInUser) {
        while (true) {
            System.out.println("\nPOST MENU");
            System.out.println("1. Create Post");
            System.out.println("2. View All Posts");
            System.out.println("3. Like Post");
            System.out.println("4. Comment on Post");
            System.out.println("5. Exit");
            System.out.print("Choose option: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input!");
                continue;
            }

            switch (choice) {
                case 1 -> createPost(loggedInUser);
                case 2 -> viewPosts();
                case 3 -> likePost();
                case 4 -> commentPost();
                case 5 -> {
                    System.out.println("Exiting post menu.");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void createPost(User user) {
        System.out.print("Enter post id (integer): ");
        int postId = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter post content: ");
        String content = scanner.nextLine();

        Post post = new Post(postId, content, new Date());
        postService.createPost(post);
        System.out.println("Post created successfully!");
    }

    private void viewPosts() {
        List<Post> posts = postService.getAllPosts();
        if (posts.isEmpty()) {
            System.out.println("No posts found.");
            return;
        }
        for (Post p : posts) {
            System.out.println(p);
        }
    }

    private void likePost() {
        System.out.print("Enter post id to like: ");
        int postId = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter your username: ");
        String username = scanner.nextLine();

        boolean liked = postService.likePost(postId, username);
        System.out.println(liked ? "You have liked this post." : "You already liked this post or post not found.");
    }

    private void commentPost() {
        System.out.print("Enter post id to comment on: ");
        int postId = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter your username: ");
        String username = scanner.nextLine();
        System.out.print("Enter your comment: ");
        String commentText = scanner.nextLine();

        postService.commentPost(postId, username, commentText);
        System.out.println("Comment added successfully.");
    }
}