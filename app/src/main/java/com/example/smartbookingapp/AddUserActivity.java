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

            String first = editFirstName.getText().toString();
            String last = editLastName.getText().toString();
            String email = editEmail.getText().toString();
            String phone = editPhone.getText().toString();

            User newUser = new User(first, last, email, phone, "CUSTOMER");

            // Φτιάχνουμε την επικοινωνία περνώντας το "this" (δηλαδή αυτήν την οθόνη)
            ApiService apiService = RetrofitClient.getClient(this).create(ApiService.class);

// Κάνουμε κανονικά την κλήση
            Call<User> call = apiService.createUser(newUser);
            call.enqueue(new Callback<User>() {
                @Override
                public void onResponse(Call<User> call, Response<User> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(AddUserActivity.this, "Αποθηκεύτηκε επιτυχώς!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(AddUserActivity.this, "Σφάλμα αποθήκευσης", Toast.LENGTH_SHORT).show();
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