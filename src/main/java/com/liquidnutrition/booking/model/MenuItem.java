package com.liquidnutrition.booking.model;
import com.liquidnutrition.food.model.Food;

import java.io.Serializable;

/** Lop thuc the Chi tiet mot mon an trong thuc don da chi dinh. */
public class MenuItem implements Serializable {
    private int id;
    private float quantity;          // so khau phan
    private double currentCalories;  // calo thuc te = quantity * food.calories
    private Food food;

    public MenuItem() {
        super();
    }

    public MenuItem(Food food, float quantity) {
        this.food = food;
        this.quantity = quantity;
        this.currentCalories = food.getCalories() * quantity;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public float getQuantity() { return quantity; }
    public void setQuantity(float quantity) { this.quantity = quantity; }
    public double getCurrentCalories() { return currentCalories; }
    public void setCurrentCalories(double currentCalories) { this.currentCalories = currentCalories; }
    public Food getFood() { return food; }
    public void setFood(Food food) { this.food = food; }
}
