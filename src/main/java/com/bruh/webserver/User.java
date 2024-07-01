package com.bruh.webserver;

public class User {
    private String username;
    private String password;
    private String email;
    private UserType userType;
    private double balance;

    public User() {

    }

    public User(String username, String password, String email, UserType userType, double balance) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.userType = userType;
        this.balance = balance;
    }

    public UserType getUserType() {
        return userType;
    }
    public User setUserType(UserType userType) {
        this.userType = userType;
        return this;
    }
    public String getUsername() {
        return username;
    }
    public User setUsername(String username) {
        this.username = username;
        return this;
    }
    public String getPassword() {
        return password;
    }
    public User setPassword(String password) {
        this.password = password;
        return this;
    }
    public String getEmail() {
        return email;
    }
    public User setEmail(String email) {
        this.email = email;
        return this;
    }

    

    @Override
    public String toString() {
        return username + "|" + password + "|" + email + "|" + userType + "|" + balance;
    }

    @Override
    public boolean equals(Object obj) {
        return obj != null && obj instanceof User && ((User) obj).getUsername().equals(username);
    }

    public double getBalance() {
        return balance;
    }

    public User setBalance(double balance) {
        this.balance = balance;
        return this;
    }
}
