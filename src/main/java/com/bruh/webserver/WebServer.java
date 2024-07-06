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
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class WebServer {

    private static final Logger logger = Logger.getLogger(WebServer.class.getName());

    static {
        try {
            FileHandler fileHandler = new FileHandler("webserver.log", true);
            fileHandler.setFormatter(new SimpleFormatter());
            logger.addHandler(fileHandler);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {

        port(80);
        staticFiles.externalLocation("C:\\Users\\intel\\Documents\\NetBeansProjects\\WebServer\\public");
        before((request, response) -> response.type("application/json"));

        get("/", (req, res) -> {
            String username = req.session().attribute("user");
            String ip = req.ip();
            logger.info("Redirecting to home - User: " + (username != null ? username : "anonymous") + ", IP: " + ip);
            return ShapoAPI.redirectToHome(req, res);
        });

        get("/login", (req, res)-> {
            String ip = req.ip();
            logger.info("Redirecting to Signin.html - User: anonymous, IP: " + ip);
            res.redirect("/Signin.html");
            return null;
        });

        get("/checkout", (req, res) -> {
            String username = req.session().attribute("user");
            String ip = req.ip();
            if (username == null) {
                logger.warning("User not logged in, redirecting to login - IP: " + ip);
                res.redirect("/login");
            } else {
                try {
                    String htmlContent = new String(Files.readAllBytes(Paths.get("public/checkout.html")));
                    res.type("text/html");
                    logger.info("Loading checkout page - User: " + username + ", IP: " + ip);
                    return htmlContent;
                } catch (IOException e) {
                    logger.severe("Error loading checkout page - User: " + username + ", IP: " + ip + ", Error: " + e.getMessage());
                    res.status(500);
                    return "Error loading checkout page";
                }
            }
            return null;
        });

        get("/success", (req, res) -> {
            String ip = req.ip();
            try {
                String htmlContent = new String(Files.readAllBytes(Paths.get("public/endbanner.html")));
                res.type("text/html");
                logger.info("Loading success page - User: anonymous, IP: " + ip);
                return htmlContent;
            } catch (IOException e) {
                logger.severe("Error loading success page - User: anonymous, IP: " + ip + ", Error: " + e.getMessage());
                res.status(500);
                return "Error loading success page";
            }
        });

        
        post("/login", (req, res) -> {
            String ip = req.ip();
            logger.info("Processing login - User: anonymous, IP: " + ip);
            return ShapoAPI.loginPost(req, res);
        });
        post("/logout", (req, res) -> {
            String username = req.session().attribute("user");
            String ip = req.ip();
            logger.info("Processing logout - User: " + (username != null ? username : "anonymous") + ", IP: " + ip);
            req.session().removeAttribute("user");
            res.redirect("/Signin.html");
            return null;
        });
        post("/signup", (req, res) -> {
            String ip = req.ip();
            logger.info("Processing signup - User: anonymous, IP: " + ip);
            return ShapoAPI.signup(req, res);
        });
        get("/home", (req, res) -> { 
            String username = req.session().attribute("user");
            String ip = req.ip();
            logger.info("Redirecting to 2ndmain.html - User: " + (username != null ? username : "anonymous") + ", IP: " + ip);
            res.redirect("/2ndmain.html"); 
            return null;
        });
        get("/search", (req, res) -> {
            String username = req.session().attribute("user");
            String ip = req.ip();
            logger.info("Processing search - User: " + (username != null ? username : "anonymous") + ", IP: " + ip);
            return ShapoAPI.search(req, res);
        });

        get("/verify/:code", (req, res) -> {
            String username = req.session().attribute("user");
            String ip = req.ip();
            logger.info("Processing verification - User: " + (username != null ? username : "anonymous") + ", IP: " + ip);
            return ShapoAPI.verify(req, res);
        });

        get("/product/:id", (req, res) -> {
            String username = req.session().attribute("user");
            String ip = req.ip();
            try {
                String htmlContent = new String(Files.readAllBytes(Paths.get("public/product.html")));
                res.type("text/html");
                logger.info("Loading product page - User: " + (username != null ? username : "anonymous") + ", IP: " + ip);
                return htmlContent;
            } catch (IOException e) {
                logger.severe("Error loading product page - User: " + (username != null ? username : "anonymous") + ", IP: " + ip + ", Error: " + e.getMessage());
                res.status(500);
                return "Error loading product page";
            }
        });
        before("/buy", (req, res) -> {
            String username = req.session().attribute("user");
            String ip = req.ip();
            if (username == null) {
                logger.warning("User not logged in, cannot proceed to buy - IP: " + ip);
                res.status(401);
                res.body("{\"status\":\"error\",\"message\":\"User not logged in\"}");
                halt(401);
            }
        });

        post("/buy", (req, res) -> {
            String username = req.session().attribute("user");
            String ip = req.ip();
            logger.info("Processing buy - User: " + (username != null ? username : "anonymous") + ", IP: " + ip);
            return ShapoAPI.buyProducts(req, res);
        });


        path("/api", () -> { 
            path("/status", () -> {
                get("/auth", (req, res) -> {
                    String username = req.session().attribute("user");
                    String ip = req.ip();
                    logger.info("Checking auth status - User: " + (username != null ? username : "anonymous") + ", IP: " + ip);
                    return ShapoAPI.auth(req, res);
                });
            });

            path("/upload", () -> {
                before("/*", (req, res) -> {
                    String username = req.session().attribute("user");
                    String ip = req.ip();
                    logger.info("Before upload - User: " + (username != null ? username : "anonymous") + ", IP: " + ip);
                });
                post("/product", (req, res) -> {
                    String username = req.session().attribute("user");
                    String ip = req.ip();
                    logger.info("Uploading product - User: " + (username != null ? username : "anonymous") + ", IP: " + ip);
                    return ShapoAPI.uploadImagePost(req, res);
                });
            });

            path("/fetch", () -> {
                get("/products", (req, res) -> {
                    String username = req.session().attribute("user");
                    String ip = req.ip();
                    logger.info("Fetching products - User: " + (username != null ? username : "anonymous") + ", IP: " + ip);
                    return ShapoAPI.getProducts(req, res);
                });
                get("/product/:id", (req, res) -> {
                    String username = req.session().attribute("user");
                    String ip = req.ip();
                    logger.info("Fetching product by ID - User: " + (username != null ? username : "anonymous") + ", IP: " + ip);
                    return ShapoAPI.getProductById(req, res);
                });
                get("/user", (req, res) -> {
                    String username = req.session().attribute("user");
                    String ip = req.ip();
                    logger.info("Fetching user info - User: " + (username != null ? username : "anonymous") + ", IP: " + ip);
                    return ShapoAPI.getUserInfo(req, res);
                });
            });
        });

        
        before("/admin", (req, res) -> {
            String username = req.session().attribute("user");
            String ip = req.ip();
            if (username == null) {
                logger.warning("User not logged in, redirecting to home - IP: " + ip);
                res.redirect("/home");
                halt(403);
            }

            User user = UserManager.get(username);
            if (user == null || user.getUserType() != UserType.ADMIN) {
                logger.warning("User is not admin, redirecting to home - User: " + username + ", IP: " + ip);
                res.redirect("/home");
                halt(403);
            }
        });

        get("/admin", (req, res)-> {
            String username = req.session().attribute("user");
            String ip = req.ip();
            try {
                String htmlContent = new String(Files.readAllBytes(Paths.get("public/apps-ecommerce-sellers.html")));
                res.type("text/html");
                logger.info("Loading admin page - User: " + (username != null ? username : "anonymous") + ", IP: " + ip);
                return htmlContent;
            } catch (IOException e) {
                logger.severe("Error loading admin page - User: " + (username != null ? username : "anonymous") + ", IP: " + ip + ", Error: " + e.getMessage());
                res.status(500);
                return "Error loading admin page";
            }
        });
    

        before("/seller", (req, res) -> {
            String username = req.session().attribute("user");
            String ip = req.ip();
            if (username == null) {
                logger.warning("User not logged in, redirecting to home - IP: " + ip);
                res.redirect("/home");
                halt(403);
            }

            User user = UserManager.get(username);
            if (user == null || user.getUserType() != UserType.SELLER) {
                logger.warning("User is not seller, redirecting to home - User: " + username + ", IP: " + ip);
                res.redirect("/home");
                halt(403);
            }
        });

        get("/seller", (req, res) -> {
            String username = req.session().attribute("user");
            String ip = req.ip();
            try {
                String htmlContent = new String(Files.readAllBytes(Paths.get("public/apps-ecommerce-seller-details.html")));
                res.type("text/html");
                logger.info("Loading seller page - User: " + (username != null ? username : "anonymous") + ", IP: " + ip);
                return htmlContent;
            } catch (IOException e) {
                logger.severe("Error loading seller page - User: " + (username != null ? username : "anonymous") + ", IP: " + ip + ", Error: " + e.getMessage());
                res.status(500);
                return "Error loading seller page";
            }
        });
    }
}