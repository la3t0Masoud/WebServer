package com.bruh.webserver;
import static spark.Spark.before;
import static spark.Spark.get;
import static spark.Spark.halt;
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

        get("/", (req, res) -> ShapoAPI.redirectToHome(req, res));

        get("/login", (req, res)-> {
            res.redirect("/Signin.html");
            return null;
        });

        get("/checkout", (req, res) -> {
            String username = req.session().attribute("user");
            if (username == null) {
                res.redirect("/login");
            } else {
                try {
                    String htmlContent = new String(Files.readAllBytes(Paths.get("public/checkout.html")));
                    res.type("text/html");
                    return htmlContent;
                } catch (IOException e) {
                    res.status(500);
                    return "Error loading checkout page";
                }
            }
            return null;
        });

        get("/success", (req, res) -> {
            try {
                String htmlContent = new String(Files.readAllBytes(Paths.get("public/endbanner.html")));
                res.type("text/html");
                return htmlContent;
            } catch (IOException e) {
                res.status(500);
                return "Error loading success page";
            }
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
        before("/buy", (req, res) -> {
            String username = req.session().attribute("user");
            if (username == null) {
                res.status(401);
                res.body("{\"status\":\"error\",\"message\":\"User not logged in\"}");
                halt(401);
            }
        });

        post("/buy", (req, res) -> ShapoAPI.buyProducts(req, res));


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

        
        before("/admin", (req, res) -> {
            String username = req.session().attribute("user");
            if (username == null) {
                res.redirect("/home");
                halt(403);
            }

            User user = UserManager.get(username);
            if (user == null || user.getUserType() != UserType.ADMIN) {
                res.redirect("/home");
                halt(403);
            }
        });

        get("/admin", (req, res)-> {
            try {
                String htmlContent = new String(Files.readAllBytes(Paths.get("public/apps-ecommerce-sellers.html")));
                res.type("text/html");
                return htmlContent;
            } catch (IOException e) {
                res.status(500);
                return "Error loading product page";
            }
        });
    

        before("/seller", (req, res) -> {
            String username = req.session().attribute("user");
            if (username == null) {
                res.redirect("/home");
                halt(403);
            }

            User user = UserManager.get(username);
            if (user == null || user.getUserType() != UserType.SELLER) {
                res.redirect("/home");
                halt(403);
            }
        });

        get("/seller", (req, res) -> {
            try {
                String htmlContent = new String(Files.readAllBytes(Paths.get("public/apps-ecommerce-seller-details.html")));
                res.type("text/html");
                return htmlContent;
            } catch (IOException e) {
                res.status(500);
                return "Error loading product page";
            }
        });
    }
}