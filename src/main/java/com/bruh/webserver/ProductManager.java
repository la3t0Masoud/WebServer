package com.bruh.webserver;

import java.sql.SQLException;
import java.util.ArrayList;

public class ProductManager {
    public static boolean exists(int id) {
        var sql = "SELECT id FROM products WHERE id = ?";
        boolean answer = false;
        try (var conn = Data.connect();
             var pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            var rs = pstmt.executeQuery();
            answer = rs.next();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return answer;
    }

    public static Product get(int id) {
        Product product = null;
        var sql = "SELECT * FROM products WHERE id = ?";
        try (var conn = Data.connect();
             var pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            var rs = pstmt.executeQuery();
            if (rs.next()) {
                product = new Product()
                    .setId(id)
                    .setName(rs.getString("name"))
                    .setDescription(rs.getString("description"))
                    .setPrice(rs.getDouble("price"))
                    .setSeller(rs.getString("seller")); 
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return product;
    }

    public static ArrayList<Product> search(String query) {
        String[] words = query.split(" ");
        var sql = "SELECT * FROM products WHERE ";

        for (int i = 0; i < words.length; i++) {
            sql += "name LIKE ?";
            if (i < words.length-1)
                sql += " OR ";
        }

        ArrayList<Product> results = new ArrayList<>();
        try (var conn = Data.connect();
             var pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < words.length; i++) {
                pstmt.setString(i+1, "%" + words[i] + "%");
            }
            var rs = pstmt.executeQuery();
            while (rs.next()) {
                Product product = new Product()
                    .setId(rs.getInt("id"))
                    .setName(rs.getString("name"))
                    .setDescription(rs.getString("description"))
                    .setPrice(rs.getDouble("price"))
                    .setSeller(rs.getString("seller"));
                results.add(product);
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }

        return results;
    }

    public static ArrayList<Product> getProducts(int limit) {
        var sql = "SELECT * FROM products LIMIT ?";
        ArrayList<Product> results = new ArrayList<>();
        try (var conn = Data.connect();
             var pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            var rs = pstmt.executeQuery();
            while (rs.next()) {
                Product product = new Product()
                    .setId(rs.getInt("id"))
                    .setName(rs.getString("name"))
                    .setDescription(rs.getString("description"))
                    .setPrice(rs.getDouble("price"))
                    .setSeller(rs.getString("seller"));
                results.add(product);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return results;
    }

    public static void add(Product product) {
        var sql = "INSERT INTO products (name, description, price, seller) VALUES (?, ?, ?, ?)";
        try (var conn = Data.connect();
             var pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, product.getName());
            pstmt.setString(2, product.getDescription());
            pstmt.setDouble(3, product.getPrice());
            pstmt.setString(4, product.getSeller());
            pstmt.executeUpdate();

            try (var rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    product.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }
}
