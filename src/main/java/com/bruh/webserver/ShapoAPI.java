package com.bruh.webserver;

import java.util.ArrayList;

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
        ArrayList<Product> results = ProductManager.search(req.queryParams("words"));
        res.type("application/json");
        Gson gson = new Gson();
        return gson.toJson(results);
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
}
