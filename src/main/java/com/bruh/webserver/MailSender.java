package com.bruh.webserver;

import java.util.HashMap;
import java.util.Properties;
import java.util.Random;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

public class MailSender {
    public static HashMap<String, User> confirmation = new HashMap<>();

    private static String generateCode(int length) {
        String SALTCHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";

        StringBuilder salt = new StringBuilder();
        
        Random rnd = new Random();
        
        while (salt.length() < length) { // length of the random string.
            int index = (int) (rnd.nextFloat() * SALTCHARS.length());
            salt.append(SALTCHARS.charAt(index));
        }
        String saltStr = salt.toString();
        return saltStr;
    }

    public static void addCode(User user) {
        String code = user.getUsername() + generateCode(6);
        confirmation.put(code, user);
        send(user.getEmail(), "Verify you Shapo account", "<!DOCTYPE html><html><head><meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\"><style>.button { display: inline-block; padding: 10px 20px; font-size: 16px; color: white; background-color: #007BFF; text-decoration: none; border-radius: 5px; }</style></head><body><h1>Welcome to Our Service</h1><p>Thank you for joining us. Click the button below to get started:</p><a href=\"http://localhost:8080/verify/" + code + "\" class=\"button\">Get Started</a><p>If you have any questions, feel free to <a href=\"mailto:ergrammer@yahoo.com\">contact us</a>.</p></body></html>\r\n" + //
                        "");
    }

    public static User getUser(String code) {
        return confirmation.get(code);
    }

    public static void send(String to, String subject, String text) {
        final String from = "ergrammer@yahoo.com";
        final String username = "ergrammer@yahoo.com";
        final String password = "ploavaofepfneeok";
        String host = "smtp.mail.yahoo.com";
        Properties properties = new Properties();
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.ssl.enable", "true"); // Enable SSL
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", "465");
        properties.put("mail.debug", "true");
        properties.put("mail.smtp.socketFactory.port", "465");

        properties.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        properties.put("mail.smtp.socketFactory.fallback", "false");

        Session session = Session.getInstance(properties, new jakarta.mail.Authenticator() {
            protected jakarta.mail.PasswordAuthentication getPasswordAuthentication() {
                return new jakarta.mail.PasswordAuthentication(username, password);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setContent(text, "text/html; charset=utf-8");
            Transport.send(message);
        } catch (MessagingException e) {
            System.err.println(e.getMessage());
        }
    }
}
