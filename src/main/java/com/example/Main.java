package com.example;

import com.example.controller.UserController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("Starting Social Media Application User Module.");

        try {
            UserController userController = new UserController();
            userController.start();
        } catch (Exception e) {
            logger.error("Unexpected error occurred in main application.", e);
        } finally {
            logger.info("Social Media Application terminated.");
            System.out.println("Thank you for using Social Media App!");
        }
    }
}