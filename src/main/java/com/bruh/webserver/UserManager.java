package com.bruh.webserver;
import java.sql.SQLException;

public class UserManager {
    public static boolean exists(String username) {
        var sql = "SELECT username FROM users WHERE username = ?";
        boolean answer = false;
        try (var conn = Data.connect();
             var pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            var rs = pstmt.executeQuery();
            answer = rs.next();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return answer;
    }

    public static User get(String username) {
        User user = null;
        var sql = "SELECT * FROM users WHERE username = ?";
        try (var conn = Data.connect();
             var pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            var rs = pstmt.executeQuery();
            if (rs.next()) {
                user = new User()
                    .setUsername(username)
                    .setPassword(rs.getString("password"))
                    .setEmail(rs.getString("email"))
                    .setUserType(UserType.valueOf(rs.getString("userType")))
                    .setBalance(rs.getDouble("balance"));
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return user;
    }

    public static boolean add(User user) {
        if (exists(user.getUsername()))
            return false;
        var sql = "INSERT INTO users (username, password, email, userType, balance) VALUES (?, ?, ?, ?, ?)";
        try (var conn = Data.connect();
             var pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getUserType().toString());
            pstmt.setDouble(5, user.getBalance());;
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return true;
    }

    public static void delete(String username) {
        var sql = "DELETE FROM users WHERE username = ?";
        try (var conn = Data.connect();
             var pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    public static void changePassword(String username, String password) {
        var sql = "UPDATE users SET password = ? WHERE username = ?";
        try (var conn = Data.connect();
             var pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, password);
            pstmt.setString(2, username);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    public static void changeUsername(String username, String newUsername) {
        var sql = "UPDATE users SET username = ? WHERE username = ?";
        try (var conn = Data.connect();
             var pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newUsername);
            pstmt.setString(2, username);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    public static void changeEmail(String username, String email) {
        var sql = "UPDATE users SET email = ? WHERE username = ?";
        try (var conn = Data.connect();
             var pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            pstmt.setString(2, username);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    public static void changeBalance(String username, double balance) {
        var sql = "UPDATE users SET username = ? WHERE username = ?";
        try (var conn = Data.connect();
             var pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, balance);
            pstmt.setString(2, username);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    public static void changeUserType(String username, UserType userType) {
        var sql = "UPDATE users SET userType = ? WHERE username = ?";
        try (var conn = Data.connect();
             var pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userType.toString());
            pstmt.setString(2, username);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }
}
