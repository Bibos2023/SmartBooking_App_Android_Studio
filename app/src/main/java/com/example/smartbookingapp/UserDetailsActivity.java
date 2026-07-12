package com.example.smartbookingapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.TextView;

public class UserDetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_details);

        // Ξυπνάμε το βελάκι επιστροφής στην πάνω μπάρα!
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Επιστροφή"); // Αλλάζει τον τίτλο της μπάρας
        }

        TextView textName = findViewById(R.id.detail_name);
        TextView textEmail = findViewById(R.id.detail_email);

        String firstName = getIntent().getStringExtra("FIRST_NAME");
        String lastName = getIntent().getStringExtra("LAST_NAME");
        String email = getIntent().getStringExtra("EMAIL");

        if (firstName != null && lastName != null) {
            textName.setText(firstName + " " + lastName);
        }
        if (email != null) {
            textEmail.setText(email);
        }

        findViewById(R.id.btn_user_bookings).setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(UserDetailsActivity.this, BookingsActivity.class);
            intent.putExtra("FILTER_EMAIL", getIntent().getStringExtra("EMAIL"));
            startActivity(intent);
        });
// Το δικό μας κουμπί επιστροφής
        findViewById(R.id.btn_back_user_details).setOnClickListener(v -> {
            finish(); // Κλείνει το προφίλ και γυρνάει στην αρχική!
        });
    }


    // Τι γίνεται όταν ο χρήστης πατάει τα κουμπιά της πάνω μπάρας;
    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish(); // Η μαγική λέξη: "Σκότωσε" αυτή την οθόνη και γύρνα στην προηγούμενη!
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}