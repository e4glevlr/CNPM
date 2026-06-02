package com.liquidnutrition.booking.model;
import com.liquidnutrition.food.model.Package;

import java.io.Serializable;

/**
 * Lop tach quan he n-n giua Booking va Package (lieu trinh gop nhieu goi nho).
 * Luu don gia chot ({@code price}) tai thoi diem dat de bao toan doanh thu lich su.
 */
public class BookedPackage implements Serializable {
    private int id;
    private Package consultationPackage; // 'package' la tu khoa Java nen dat ten khac
    private int quantity = 1;
    private double price;

    public BookedPackage() {
        super();
    }

    public BookedPackage(Package consultationPackage, int quantity, double price) {
        this.consultationPackage = consultationPackage;
        this.quantity = quantity;
        this.price = price;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Package getConsultationPackage() { return consultationPackage; }
    public void setConsultationPackage(Package consultationPackage) { this.consultationPackage = consultationPackage; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getSubTotal() {
        return price * quantity;
    }
}
