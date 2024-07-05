package com.bruh.webserver;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import javax.servlet.MultipartConfigElement;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import spark.Request;
import spark.Response;
public class ShapoAPI {
    public static Object loginPost(Request req, Response res) {
        JsonObject requestJson = JsonParser.parseString(req.body()).getAsJsonObject();
        
        String username = requestJson.get("username").getAsString();
        String password = requestJson.get("password").getAsString();

        User user = UserManager.get(username);
        JsonObject responseJson = new JsonObject();

        if (user == null) {
            responseJson.addProperty("status", "error");
            responseJson.addProperty("message", "User does not exist");
        }
        else if (user.getPassword().equals(password)) {
            req.session().attribute("user", username);
            responseJson.addProperty("status", "success");
        } else {
            responseJson.addProperty("status", "error");
            responseJson.addProperty("message", "Wrong password");
        }

        return responseJson.toString();
    }

    public static Object verify(Request req, Response res) {
        String code = req.params(":code");
        User user = MailSender.getUser(code);
        if (user != null) {
            UserManager.add(user);
            req.session().attribute("user", user.getUsername());
            MailSender.confirmation.put(code, null);
            res.redirect("/home");
        } else {
            res.status(400);
        }

        return null;
    }

    public static Object signup(Request req, Response res) {
        JsonObject requestJson = JsonParser.parseString(req.body()).getAsJsonObject();
        
        String username = requestJson.get("username").getAsString();
        String email = requestJson.get("email").getAsString();
        String password = requestJson.get("password").getAsString();

        JsonObject responseJson = new JsonObject();

        if (UserManager.get(username) != null) {
            responseJson.addProperty("status", "error");
            responseJson.addProperty("message", "Username is taken");
        }
        else {
            User user = new User().setUsername(username)
                                  .setPassword(password)
                                  .setEmail(email)
                                  .setUserType(UserType.CUSTOMER)
                                  .setBalance(0);
            MailSender.addCode(user);
            responseJson.addProperty("status", "success");
        }

        return responseJson.toString();
    }

    public static Object search(Request req, Response res) {
        ArrayList<Product> results = ProductManager.search(req.queryParams("query"));
        res.type("application/json");
        Gson gson = new Gson();
        return gson.toJson(results);
    }

    public static Object getProducts(Request req, Response res) {
        res.type("application/json");
        return new Gson().toJson(ProductManager.getProducts(20));
    }

    public static Object auth(Request req, Response res) {
        JsonObject responseJson = new JsonObject();
        if (req.session().attribute("user") == null) {
            responseJson.addProperty("auth", "false");
        } else {
            responseJson.addProperty("auth", "true");
            responseJson.addProperty("username", (String) req.session().attribute("user"));
        }
        return responseJson;
    }

    public static Object getUserInfo(Request req, Response res) {
        JsonObject responseJson = new JsonObject();
        if (req.session().attribute("user") == null) {
            responseJson.addProperty("status", "error");
            responseJson.addProperty("message", "User not logged in");
        } else {
            String username = (String) req.session().attribute("user");
            User user = UserManager.get(username);
            if (user != null) {
                responseJson.addProperty("status", "success");
                responseJson.addProperty("username", user.getUsername());
                responseJson.addProperty("email", user.getEmail());
                responseJson.addProperty("userType", user.getUserType().toString());
                responseJson.addProperty("balance", user.getBalance());
            } else {
                responseJson.addProperty("status", "error");
                responseJson.addProperty("message", "User not found");
            }
        }
        return responseJson.toString();
    }

    public static Object uploadImagePost(Request req, Response res) {
        req.attribute("org.eclipse.jetty.multipartConfig", new MultipartConfigElement("/temp"));
        JsonObject requestJson = null;
        try {
            requestJson = JsonParser.parseString(new String(req.raw().getPart("product_data").getInputStream().readAllBytes())).getAsJsonObject();
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }

        JsonObject responseJson = new JsonObject();
        
        Product product = new Product()
            .setName(requestJson.get("name").getAsString())
            .setDescription(requestJson.get("description").getAsString())
            .setPrice(requestJson.get("price").getAsDouble())
            .setSeller((String) req.session().attribute("user"));
        
        ProductManager.add(product);
        String format = ".jpg";
        try (InputStream is = req.raw().getPart("uploaded_file").getInputStream()) {
            Files.copy(is, product.getImagePath(format));
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
        responseJson.addProperty("status", "success");
        responseJson.addProperty("image_path", product.getImagePath(format).toString());
        return responseJson.toString();
    }
    public static Object getProductById(Request req, Response res) {
        int productId = Integer.parseInt(req.params(":id"));
        Product product = ProductManager.get(productId);
        res.type("application/json");
        if (product != null) {
            res.status(200);
            return new Gson().toJson(product);
        } else {
            res.status(404);
            JsonObject responseJson = new JsonObject();
            responseJson.addProperty("status", "error");
            responseJson.addProperty("message", "Product not found");
            return responseJson.toString();
        }
    }

    public static Object buyProducts(Request req, Response res) {
        JsonObject requestJson = JsonParser.parseString(req.body()).getAsJsonObject();
        com.google.gson.JsonArray productsArray = requestJson.getAsJsonArray("products");
        String username = req.session().attribute("user");

        double totalCost = 0.0;
        for (com.google.gson.JsonElement productElement : productsArray) {
            JsonObject productJson = productElement.getAsJsonObject();
            int productId = productJson.get("product_id").getAsInt();
            int quantity = productJson.get("quantity").getAsInt();
            Product product = ProductManager.get(productId);
            if (product != null) {
                totalCost += product.getPrice() * quantity;
            } else {
                res.status(404);
                JsonObject responseJson = new JsonObject();
                responseJson.addProperty("status", "error");
                responseJson.addProperty("message", "Product with ID " + productId + " not found");
                return responseJson.toString();
            }
        }

        User user = UserManager.get(username);
        if (user.getBalance() < totalCost) {
            res.status(400);
            JsonObject responseJson = new JsonObject();
            responseJson.addProperty("status", "error");
            responseJson.addProperty("message", "Insufficient balance");
            return responseJson.toString();
        }

        // Deduct the total cost from the buyer's balance
        UserManager.changeBalance(username, user.getBalance() - totalCost);

        // Increase the balance of each seller
        for (com.google.gson.JsonElement productElement : productsArray) {
            JsonObject productJson = productElement.getAsJsonObject();
            int productId = productJson.get("product_id").getAsInt();
            int quantity = productJson.get("quantity").getAsInt();
            Product product = ProductManager.get(productId);
            if (product != null) {
                String sellerUsername = product.getSeller();
                User seller = UserManager.get(sellerUsername);
                if (seller != null) {
                    double amountToAdd = product.getPrice() * quantity;
                    UserManager.changeBalance(sellerUsername, seller.getBalance() + amountToAdd);
                }
            }
        }

        res.status(200);
        JsonObject responseJson = new JsonObject();
        responseJson.addProperty("status", "success");
        responseJson.addProperty("message", "Purchase successful");
        return responseJson.toString();
    }

    public static Object redirectToHome(Request req, Response res) {
        String username = req.session().attribute("user");
        if (username == null) {
            res.redirect("/home");
            return null;
        }

        User user = UserManager.get(username);
        if (user == null) {
            res.redirect("/home");
            return null;
        }

        switch (user.getUserType()) {
            case CUSTOMER:
                res.redirect("/home");
                break;
            case SELLER:
                res.redirect("/seller");
                break;
            case ADMIN:
                res.redirect("/admin");
                break;
            default:
                res.redirect("/home");
                break;
        }
        return null;
    }
}
