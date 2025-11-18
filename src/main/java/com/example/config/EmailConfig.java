package com.example.config;

import java.util.Properties;
import jakarta.mail.*;

public class EmailConfig {

    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587"; // TLS port
    private static final String EMAIL_USERNAME = "trivikram861@gmail.com";
    private static final String EMAIL_PASSWORD = "bmypsgpxiciwofiz";

    public static Session getEmailSession() {
        Properties props = new Properties();

        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);
        props.put("mail.smtp.ssl.protocols", "TLSv1.2");

        return Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL_USERNAME, EMAIL_PASSWORD);
            }
        });
    }

    public static String getSenderEmail() {
        return EMAIL_USERNAME;
    }
}