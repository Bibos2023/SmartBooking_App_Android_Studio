package com.example.smartbookingapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddUserActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_user);

        EditText editFirstName = findViewById(R.id.edit_first_name);
        EditText editLastName = findViewById(R.id.edit_last_name);
        EditText editEmail = findViewById(R.id.edit_email);
        EditText editPhone = findViewById(R.id.edit_phone);
        Button btnSave = findViewById(R.id.btn_save_user);

        btnSave.setOnClickListener(v -> {
            String first = editFirstName.getText().toString().trim();
            String last = editLastName.getText().toString().trim();
            String email = editEmail.getText().toString().trim();
            String phone = editPhone.getText().toString().trim();

            if (first.isEmpty() || last.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                Toast.makeText(AddUserActivity.this, "Συμπληρώστε όλα τα πεδία!", Toast.LENGTH_SHORT).show();
                return;
            }

            User newUser = new User(first, last, email, phone, "USER");

            ApiService apiService = RetrofitClient.getClient(this).create(ApiService.class);
            Call<User> call = apiService.addCustomer(newUser);
            call.enqueue(new Callback<User>() {
                @Override
                public void onResponse(Call<User> call, Response<User> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(AddUserActivity.this, "Ο πελάτης προστέθηκε επιτυχώς!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        String msg = "Σφάλμα αποθήκευσης (" + response.code() + ")";
                        try {
                            if (response.errorBody() != null) {
                                String body = response.errorBody().string();
                                if (!body.isEmpty()) {
                                    msg = body;
                                }
                            }
                        } catch (Exception ignored) {}
                        Toast.makeText(AddUserActivity.this, msg, Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<User> call, Throwable t) {
                    Toast.makeText(AddUserActivity.this, "Σφάλμα δικτύου", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}