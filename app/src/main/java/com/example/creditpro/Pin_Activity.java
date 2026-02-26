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

public class Pin_Activity extends AppCompatActivity {

    private static final String TAG = "Pin_Activity";

    EditText etPin;
    Button btnVerifyPin;
    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pin);

        etPin        = findViewById(R.id.etPin);
        btnVerifyPin = findViewById(R.id.btnContinue);
        progressBar  = findViewById(R.id.progressBar);

        progressBar.setVisibility(View.GONE);

        btnVerifyPin.setOnClickListener(v -> {
            String pin = etPin.getText().toString().trim();
            if (pin.isEmpty()) {
                etPin.setError("Enter your PIN");
                etPin.requestFocus();
                return;
            }
            if (pin.length() != 4) {
                etPin.setError("PIN must be 4 digits");
                etPin.requestFocus();
                return;
            }
            verifyPin(pin);
        });
    }

    private void verifyPin(String pin) {
        progressBar.setVisibility(View.VISIBLE);
        btnVerifyPin.setEnabled(false);

        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        Call<PinResponse> call = apiService.verifyPin(pin);

        call.enqueue(new Callback<PinResponse>() {
            @Override
            public void onResponse(Call<PinResponse> call, Response<PinResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnVerifyPin.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    PinResponse res = response.body();
                    if ("success".equals(res.getStatus())) {
                        savePinSession(res.getUserId(), res.getEmail());
                        Toast.makeText(Pin_Activity.this, "PIN Verified!", Toast.LENGTH_SHORT).show();
                        goToDashboard();
                    } else {
                        Toast.makeText(Pin_Activity.this, res.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(Pin_Activity.this, "Server error: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<PinResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnVerifyPin.setEnabled(true);
                Log.e(TAG, "onFailure: " + t.getMessage());
                Toast.makeText(Pin_Activity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void savePinSession(String userId, String email) {
        getSharedPreferences("CreditProSession", MODE_PRIVATE)
                .edit()
                .putString("user_id", userId)
                .putString("email", email)
                .putBoolean("pin_verified", true)
                .apply();
    }

    private void goToDashboard() {
        Intent intent = new Intent(Pin_Activity.this, Dashboard_Activity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}