package com.example.smartbookingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tokenManager = new TokenManager(this);

        // Αν ο χρήστης έχει ήδη Token, τον πάμε κατευθείαν στα ραντεβού χωρίς Login!
        if (tokenManager.getToken() != null) {
            goToMainActivity();
        }

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Συμπληρώστε όλα τα πεδία", Toast.LENGTH_SHORT).show();
                return;
            }

            performLogin(email, password);
        });
    }

    private void performLogin(String email, String password) {
        // Φτιάχνουμε το αίτημα (αυτό που κάναμε στο Postman)
        LoginRequest request = new LoginRequest(email, password);

        // Φέρνουμε το Interface του Retrofit (Βάλε το όνομα του δικού σου interface αν διαφέρει)
        ApiService apiService = RetrofitClient.getClient(this).create(ApiService.class);

        apiService.loginUser(request).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Πήραμε το Token! Το αποθηκεύουμε στην "Τσέπη"
                    String token = response.body().getToken();
                    tokenManager.saveToken(token);

                    Toast.makeText(LoginActivity.this, "Επιτυχής Σύνδεση!", Toast.LENGTH_SHORT).show();
                    goToMainActivity();
                } else {
                    Toast.makeText(LoginActivity.this, "Λάθος Στοιχεία", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Σφάλμα δικτύου: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void goToMainActivity() {
        // Άλλαξε το 'MainActivity.class' με το όνομα της κλάσης που δείχνει τη λίστα των κρατήσεων σου
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish(); // Κλείνουμε το Login για να μην μπορεί να γυρίσει πίσω με το back button
    }
}