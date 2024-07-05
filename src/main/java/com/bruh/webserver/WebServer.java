package com.bruh.webserver;
import static spark.Spark.before;
import static spark.Spark.get;
import static spark.Spark.path;
import static spark.Spark.port;
import static spark.Spark.post;
import static spark.Spark.staticFiles;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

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
        post("/logout", (req, res) -> {
            req.session().removeAttribute("user");
            res.redirect("/Signin.html");
            return null;
        });
        post("/signup", (req, res) -> ShapoAPI.signup(req, res));
        get("/home", (req, res) -> { 
            res.redirect("/2ndmain.html"); 
            return null;
        });
        get("/search", (req, res) -> ShapoAPI.search(req, res));

        get("/verify/:code", (req, res) -> ShapoAPI.verify(req, res));

        get("/product/:id", (req, res) -> {
            try {
                String htmlContent = new String(Files.readAllBytes(Paths.get("public/product.html")));
                res.type("text/html");
                return htmlContent;
            } catch (IOException e) {
                res.status(500);
                return "Error loading product page";
            }
        });

        path("/api", () -> { 
            path("/status", () -> {
                get("/auth", (req, res) -> ShapoAPI.auth(req, res));
            });

            path("/upload", () -> {
                before("/*", (req, res) -> {
                    
                });
                post("/product", (req, res) -> ShapoAPI.uploadImagePost(req, res));
            });

            path("/fetch", () -> {
                get("/products", (req, res) -> ShapoAPI.getProducts(req, res));
                get("/product/:id", (req, res) -> ShapoAPI.getProductById(req, res));
                get("/user", (req, res) -> ShapoAPI.getUserInfo(req, res));
            });
        });
    }
}