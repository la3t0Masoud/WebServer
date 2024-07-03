package com.bruh.webserver;

import java.nio.file.Path;
import java.nio.file.Paths;

public class Product {
    private int id;
    private String name;
    private String description;
    private double price;
    private String seller;
    
    public String getSeller() {
        return seller;
    }

    public Product setSeller(String seller) {
        this.seller = seller;
        return this;
    }

    public int getId() {
        return id;
    }
    
    public Product setId(int id) {
        this.id = id;
        return this;
    }
    public String getName() {
        return name;
    }
    public Product setName(String name) {
        this.name = name;
        return this;
    }
    public String getDescription() {
        return description;
    }
    public Product setDescription(String description) {
        this.description = description;
        return this;
    }
    public double getPrice() {
        return price;
    }
    public Product setPrice(double price) {
        this.price = price;
        return this;
    }
    
    public Path getImagePath(String format) {
        return Paths.get("C:\\Users\\intel\\Documents\\NetBeansProjects\\WebServer\\public\\images\\products\\" + getId() + format);
    }
}
