package com.example.creditpro;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("user_id")
    private String userId;

    @SerializedName("email")
    private String email;

    // Getters
    public String getStatus()  { return status; }
    public String getMessage() { return message; }
    public String getUserId()  { return userId; }
    public String getEmail()   { return email; }

    // Setters
    public void setStatus(String status)   { this.status  = status; }
    public void setMessage(String message) { this.message = message; }
    public void setUserId(String userId)   { this.userId  = userId; }
    public void setEmail(String email)     { this.email   = email; }
}