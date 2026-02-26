package com.example.creditpro;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Login_Activity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin;
    ProgressBar progressBar;
    ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail     = findViewById(R.id.etEmail);
        etPassword  = findViewById(R.id.etPassword);
        btnLogin    = findViewById(R.id.btnLogin);
        progressBar = findViewById(R.id.progressBar);

        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }

        apiService = RetrofitClient.getClient().create(ApiService.class);

        // Check if already logged in
        SharedPreferences prefs = getSharedPreferences("CreditProSession", MODE_PRIVATE);
        if (prefs.getBoolean("is_logged_in", false)) {
            goToPin();
        }

        if (btnLogin != null) {
            btnLogin.setOnClickListener(v -> {
                String email    = etEmail.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (email.isEmpty()) {
                    etEmail.setError("Email is required");
                    return;
                }
                if (password.isEmpty()) {
                    etPassword.setError("Password is required");
                    return;
                }

                loginUser(email, password);
            });
        }
    }

    private void loginUser(String email, String password) {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        if (btnLogin != null) btnLogin.setEnabled(false);

        Call<LoginResponse> call = apiService.loginUser(email, password);
        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                if (btnLogin != null) btnLogin.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse res = response.body();
                    Log.d("LOGIN_DEBUG", "Status: " + res.getStatus());
                    
                    if ("success".equals(res.getStatus())) {
                        saveSession(res.getUserId(), res.getEmail());
                        Toast.makeText(Login_Activity.this, "Login Successful!", Toast.LENGTH_SHORT).show();
                        goToPin();
                    } else {
                        String msg = res.getMessage() != null ? res.getMessage() : "Invalid credentials";
                        Toast.makeText(Login_Activity.this, msg, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(Login_Activity.this, "Server error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                if (btnLogin != null) btnLogin.setEnabled(true);
                Log.e("LOGIN_ERROR", t.getMessage());
                Toast.makeText(Login_Activity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveSession(String userId, String email) {
        getSharedPreferences("CreditProSession", MODE_PRIVATE)
                .edit()
                .putString("user_id", userId)
                .putString("email", email)
                .putBoolean("is_logged_in", true)
                .apply();
    }

    private void goToPin() {
        Intent intent = new Intent(Login_Activity.this, Pin_Activity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
}
