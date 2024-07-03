package com.bruh.webserver;

import java.sql.SQLException;

public class InventoryManager {
    public static void add(Product product, String storageName, int quantity) {
        var sql = "INSERT INTO inventory (product_id, storage_name, quantity) VALUES (?, ?, ?)";
        try (var conn = Data.connect();
             var pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, product.getId());
            pstmt.setString(2, storageName);
            pstmt.setInt(3, quantity);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println(storageName);
        }
    }

    public static void changeStocks(Product product, String storageName, int difference) {
        var sql = "UPDATE inventory SET quantity = ? WHERE product_id = ? AND storage_name = ?";
        try (var conn = Data.connect();
             var pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, getStocks(product, storageName) + difference);
            pstmt.setInt(2, product.getId());
            pstmt.setString(3, storageName);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    public static boolean exists(Product product, String storageName) {
        var sql = "SELECT product_id FROM inventory WHERE product_id = ? AND storage_name = ?";
        boolean result = false;
        try (var conn = Data.connect();
             var pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, product.getId());
            pstmt.setString(2, storageName);
            result = pstmt.executeQuery().next();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return result;
    }

    public static int getStocks(Product product, String storageName) {
        var sql = "SELECT quantity FROM inventory WHERE product_id = ? AND storage_name = ?";
        int quantity = 0;
        try (var conn = Data.connect();
             var pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, product.getId());
            pstmt.setString(2, storageName);
            var rs = pstmt.executeQuery();
            if (rs.next()) {
                quantity = rs.getInt("quantity");
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return quantity;
    }
}
