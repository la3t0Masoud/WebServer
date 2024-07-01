package com.bruh.webserver;
import static spark.Spark.*;
public class WebServer {

    public static void main(String[] args) {

        port(8080);
        staticFiles.location("/public");
        get("/signin", (req, res)->{ res.redirect("/Signin.html"); return null;});
    }
}