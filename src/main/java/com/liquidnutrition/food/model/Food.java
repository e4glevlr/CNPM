package com.liquidnutrition.food.model;

import java.io.Serializable;

/** Lop thuc the Mon an / Thuc pham trong co so du lieu dinh duong. */
public class Food implements Serializable {
    private int id;
    private String foodCode;
    private String category;
    private String name;
    private String description;
    private double calories;
    private double protein;
    private double carbs;
    private double fat;
    private double fiber;

    public Food() {
        super();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFoodCode() { return foodCode; }
    public void setFoodCode(String foodCode) { this.foodCode = foodCode; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getCalories() { return calories; }
    public void setCalories(double calories) { this.calories = calories; }
    public double getProtein() { return protein; }
    public void setProtein(double protein) { this.protein = protein; }
    public double getCarbs() { return carbs; }
    public void setCarbs(double carbs) { this.carbs = carbs; }
    public double getFat() { return fat; }
    public void setFat(double fat) { this.fat = fat; }
    public double getFiber() { return fiber; }
    public void setFiber(double fiber) { this.fiber = fiber; }
}
