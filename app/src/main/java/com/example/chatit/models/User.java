package com.example.chatit.models;

public class User {
    String uid;
    String name;
    String email;

    public User() {
        // Required for Firebase
    }

    public User(String uid, String name, String email) {
        this.uid = uid;
        this.name = name;
        this.email = email;
    }

    public String getUid() {
        return uid;
    }

    public String getName() {
        return name;  // ✅ Correct getter name
    }

    public String getEmail() {
        return email;
    }
}
