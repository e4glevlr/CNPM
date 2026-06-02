package com.liquidnutrition.food.model;

import java.io.Serializable;

/** Lop thuc the Goi tu van / Giao an dinh duong. */
public class Package implements Serializable {
    private int id;
    private String packageCode;
    private String name;
    private int maxDuration;
    private String description;
    private double price;

    public Package() {
        super();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getPackageCode() { return packageCode; }
    public void setPackageCode(String packageCode) { this.packageCode = packageCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getMaxDuration() { return maxDuration; }
    public void setMaxDuration(int maxDuration) { this.maxDuration = maxDuration; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    @Override
    public String toString() {
        return packageCode + " - " + name;
    }
}
