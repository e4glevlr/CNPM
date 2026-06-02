package com.liquidnutrition.customer.model;

import java.io.Serializable;

/**
 * Lop thuc the User - dai dien cho nhan su noi bo (Staff) kiem tai khoan dang nhap.
 * Phan biet vai tro bang truong {@code role}.
 */
public class User implements Serializable {
    public static final String ROLE_MANAGER = "Manager";
    public static final String ROLE_CONSULTANT = "Consultant";
    public static final String ROLE_NUTRITIONIST = "Nutritionist";

    private int id;
    private String username;
    private String password;
    private String fullName;
    private String role;
    private String phoneNumber;
    private String email;
    private String note;

    public User() {
        super();
    }

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
