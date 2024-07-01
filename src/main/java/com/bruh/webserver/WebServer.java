package com.bruh.webserver;

public class WebServer {

    public static void main(String[] args) {
        MailSender.send("cuprogrammer@gmail.com", "Testing to see if this works", "Helle to myself, if you see this message it means I was able to send an email through java");
    }
}