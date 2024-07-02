package com.bruh.webserver;
import static spark.Spark.*;
public class WebServer {

    public static void main(String[] args) {

        port(8080);
        staticFiles.externalLocation("C:\\Users\\intel\\Documents\\NetBeansProjects\\WebServer\\public");
        before((request, response) -> response.type("application/json"));
        get("/", (req, res) -> { res.redirect("/Signin.html"); return null;});
        get("/login", (req, res)->{ res.redirect("/Signin.html"); return null;});
        post("/login", (req, res) -> { return ShapoAPI.loginPost(req, res);});
        get("/home", (req, res) -> { res.redirect("/2ndmain.html"); return null;});
    }
}