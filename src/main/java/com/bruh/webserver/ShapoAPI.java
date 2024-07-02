package com.bruh.webserver;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import spark.Request;
import spark.Response;
public class ShapoAPI {
    public static Object loginPost(Request req, Response res) {
        System.out.println(req.body());
        res.type("application/json");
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
            res.redirect("/home");
        } else {
            responseJson.addProperty("status", "error");
            responseJson.addProperty("message", "Wrong password");
        }

        return responseJson.toString();
    }

    public static Object verify(Request req, Response res) {
        String code = req.params("code");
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
}
