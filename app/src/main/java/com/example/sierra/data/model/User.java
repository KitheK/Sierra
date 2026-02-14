package com.example.sierra.data.model;

public class User {
    private String name;
    private String email;
    private String bio;

    public User(String name, String email, String bio) {
        this.name = name;
        this.email = email;
        this.bio = bio;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getBio() { return bio; }
}
