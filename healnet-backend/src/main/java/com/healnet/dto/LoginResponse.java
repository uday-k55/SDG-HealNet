package com.healnet.dto;

public class LoginResponse {

    private String token;
    private String role;
    private String firstName;

    public LoginResponse(String token, String role, String firstName) {
        this.token = token;
        this.role = role;
        this.firstName = firstName;
    }

    public String getToken() {
        return token;
    }

    public String getRole() {
        return role;
    }

    public String getFirstName() {
        return firstName;
    }
}