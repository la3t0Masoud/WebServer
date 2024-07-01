package com.bruh.webserver;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Data {
    
    public static Connection connect() {
        Connection conn = null;
        try {
            String url = "jdbc:sqlite:db/shapo.db";
            conn = DriverManager.getConnection(url);
            /*System.out.println("Connection to SQLite has been established.");*/
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return conn;
    }
}
