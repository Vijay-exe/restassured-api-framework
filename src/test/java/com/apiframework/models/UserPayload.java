package com.apiframework.models;

public class UserPayload {

    private String name;
    private String job;

    // Constructor
    public UserPayload(String name, String job) {
        this.name = name;
        this.job = job;
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getJob() {
        return job;
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setJob(String job) {
        this.job = job;
    }
}