package com.example.creditpro;

import com.google.gson.annotations.SerializedName;

public class PinResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("user_id")
    private String userId;

    @SerializedName("email")
    private String email;

    public String getStatus()  { return status; }
    public String getMessage() { return message; }
    public String getUserId()  { return userId; }
    public String getEmail()   { return email; }
}