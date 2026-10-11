package com.example.smartbookingapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Σύνδεση με το γραφικό περιβάλλον (XML)
        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                UserAdapter adapter = (UserAdapter) recyclerView.getAdapter();

                if (adapter != null) {
                    User userToDelete = adapter.getUserAt(position);
                    int userId = userToDelete.getId();

                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle("Διαγραφή Πελάτη")
                            .setMessage("Είστε σίγουροι ότι θέλετε να διαγράψετε αυτόν τον πελάτη; Προσοχή: Ενδέχεται να μην επιτρέπεται αν έχει ενεργές κρατήσεις.")
                            .setIcon(android.R.drawable.ic_dialog_alert)
                            .setCancelable(false)
                            .setPositiveButton("Ναι, Διαγραφή", (dialog, which) -> {

                                adapter.removeUser(position);

                                ApiService apiService = RetrofitClient.getClient(MainActivity.this).create(ApiService.class);

                                apiService.deleteBooking(userId).enqueue(new Callback<Void>() {
                                    @Override
                                    public void onResponse(Call<Void> call, Response<Void> response) {
                                        if (response.isSuccessful()) {
                                            Toast.makeText(MainActivity.this, "Ο πελάτης διαγράφηκε!", Toast.LENGTH_SHORT).show();
                                        } else {
                                            Toast.makeText(MainActivity.this, "Αδύνατη η διαγραφή. Ίσως υπάρχουν ενεργές κρατήσεις.", Toast.LENGTH_LONG).show();
                                            adapter.notifyItemChanged(position);
                                        }
                                    }

                                    @Override
                                    public void onFailure(Call<Void> call, Throwable t) {
                                        Toast.makeText(MainActivity.this, "Σφάλμα Δικτύου", Toast.LENGTH_SHORT).show();
                                        adapter.notifyItemChanged(position);
                                    }
                                });
                            })
                            .setNegativeButton("Ακύρωση", (dialog, which) -> {
                                adapter.notifyItemChanged(position);
                            })
                            .show();
                }
            }
        }).attachToRecyclerView(recyclerView);

        // Φόρτωση των χρηστών από τον server
        fetchUsers();

        // Κουμπί Προσθήκης Νέου Χρήστη (+)
        FloatingActionButton fabAddUser = findViewById(R.id.fab_add_user);
        fabAddUser.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddUserActivity.class);
            startActivity(intent);
        });

        // Κουμπί προβολής όλων των Κρατήσεων (Στο Header)
        findViewById(R.id.btn_view_bookings).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BookingsActivity.class);
            startActivity(intent);
        });

        // Αρχικοποίηση του κουμπιού και του TokenManager
        Button btnLogout = findViewById(R.id.btnLogout);
        TokenManager tokenManager = new TokenManager(this);

        btnLogout.setOnClickListener(v -> {
            // 1. Σβήνουμε το Token από το SharedPreferences
            tokenManager.clearToken();

            // 2. Δημιουργούμε την επιστροφή στο LoginActivity
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);

            // 3. Καθαρισμός Ιστορικού (Κρίσιμο για την ασφάλεια)
            // Αυτές οι σημαίες (flags) λένε στο Android να κλείσει όλες τις προηγούμενες οθόνες.
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            // 4. Μετάβαση
            startActivity(intent);
            finish();
        });


    }

    private void fetchUsers() {

        ApiService apiService = RetrofitClient.getClient(MainActivity.this).create(ApiService.class);

        Call<List<User>> call = apiService.getAllUsers();

        call.enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<User> users = response.body();
                    UserAdapter adapter = new UserAdapter(users);
                    recyclerView.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Σφάλμα: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}