package com.bruh.webserver;
import static spark.Spark.before;
import static spark.Spark.get;
import static spark.Spark.halt;
import static spark.Spark.path;
import static spark.Spark.port;
import static spark.Spark.post;
import static spark.Spark.staticFiles;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
public class WebServer {

    public static void main(String[] args) {

        port(80);
        staticFiles.externalLocation("C:\\Users\\intel\\Documents\\NetBeansProjects\\WebServer\\public");
        before((request, response) -> response.type("application/json"));

        get("/", (req, res) -> { 
            res.redirect("/Signin.html"); 
            return null;
        });

        get("/login", (req, res)-> { 
            res.redirect("/Signin.html");
            return null;
        });

        post("/login", (req, res) -> ShapoAPI.loginPost(req, res));
        post("/signup", (req, res) -> ShapoAPI.signup(req, res));
        get("/home", (req, res) -> { 
            res.redirect("/2ndmain.html"); 
            return null;
        });

        get("/verify/:code", (req, res) -> ShapoAPI.verify(req, res));

        path("/api", () -> { 
            path("/status", () -> {
                get("/auth", (req, res) -> ShapoAPI.auth(req, res));
            });

            path("/upload", () -> {
                before((req, res) -> {
                    JsonObject requestJson = JsonParser.parseString(req.body()).getAsJsonObject();
                    JsonObject responseJson = new JsonObject();
                    int productId = requestJson.get("product_id").getAsInt();

                    if (!ProductManager.get(productId).getSeller().equals((String )req.session().attribute("user"))) {
                        responseJson.addProperty("status", "error");
                        responseJson.addProperty("message", "Access denied");
                        halt(responseJson.toString());
                    }
                });

                //post("/image")
            });
        });
    }
}