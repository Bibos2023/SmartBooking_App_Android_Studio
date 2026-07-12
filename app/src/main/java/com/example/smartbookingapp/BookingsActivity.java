package com.example.smartbookingapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookingsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bookings);

        // 1. Σύνδεση με τα ΝΕΑ IDs του XML που φτιάξαμε!
        recyclerView = findViewById(R.id.recycler_view_bookings);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_bookings);
        progressBar = findViewById(R.id.progress_bar_bookings);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 2. Το Κουμπί "Πίσω" της μπλε μπάρας
        findViewById(R.id.btn_back_bookings).setOnClickListener(v -> {
            finish(); // Κλείνει την οθόνη και γυρνάει στην αρχική
        });

        // 3. Swipe to Delete (Διαγραφή Κράτησης)
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                BookingAdapter adapter = (BookingAdapter) recyclerView.getAdapter();

                if (adapter != null) {
                    BookingDetail detailToDelete = adapter.getBookingAt(position);
                    int bookingId = detailToDelete.getBooking().getId();

                    new AlertDialog.Builder(BookingsActivity.this)
                            .setTitle("Διαγραφή Κράτησης")
                            .setMessage("Είστε σίγουροι ότι θέλετε να διαγράψετε οριστικά αυτή την κράτηση;")
                            .setIcon(android.R.drawable.ic_dialog_alert)
                            .setCancelable(false)
                            .setPositiveButton("Ναι, Διαγραφή", (dialog, which) -> {
                                adapter.removeBooking(position);

                                RetrofitClient.getApiService().deleteBooking(bookingId).enqueue(new Callback<Void>() {
                                    @Override
                                    public void onResponse(Call<Void> call, Response<Void> response) {
                                        if (response.isSuccessful()) {
                                            Toast.makeText(BookingsActivity.this, "Η κράτηση διαγράφηκε!", Toast.LENGTH_SHORT).show();
                                        } else {
                                            Toast.makeText(BookingsActivity.this, "Σφάλμα διαγραφής", Toast.LENGTH_SHORT).show();
                                            fetchBookings();
                                        }
                                    }

                                    @Override
                                    public void onFailure(Call<Void> call, Throwable t) {
                                        Toast.makeText(BookingsActivity.this, "Σφάλμα Δικτύου", Toast.LENGTH_SHORT).show();
                                        fetchBookings();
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

        // 4. Ανανέωση με τράβηγμα προς τα κάτω
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(this::fetchBookings);
        }

        // Φέρνουμε τις κρατήσεις μόλις ανοίξει η οθόνη
        fetchBookings();
    }

    private void fetchBookings() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        Call<List<BookingDetail>> call = RetrofitClient.getApiService().getAllBookingDetails();

        call.enqueue(new Callback<List<BookingDetail>>() {
            @Override
            public void onResponse(Call<List<BookingDetail>> call, Response<List<BookingDetail>> response) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    List<BookingDetail> allBookings = response.body();

                    // --- ΝΕΟΣ ΚΩΔΙΚΑΣ: ΕΛΕΓΧΟΣ ΓΙΑ ΦΙΛΤΡΟ ---
                    String filterEmail = getIntent().getStringExtra("FILTER_EMAIL");

                    if (filterEmail != null && !filterEmail.isEmpty()) {
                        // Αν υπάρχει φίλτρο (συγκεκριμένος πελάτης), φτιάχνουμε μια νέα άδεια λίστα
                        java.util.List<BookingDetail> filteredBookings = new java.util.ArrayList<>();

                        // Κρατάμε ΜΟΝΟ τα ραντεβού που ταιριάζουν στο email
                        for (BookingDetail detail : allBookings) {
                            if (detail.getBooking().getUser().getEmail().equals(filterEmail)) {
                                filteredBookings.add(detail);
                            }
                        }

                        // Ενημερώνουμε την οθόνη με τη φιλτραρισμένη λίστα
                        BookingAdapter adapter = new BookingAdapter(filteredBookings);
                        recyclerView.setAdapter(adapter);

                        if (filteredBookings.isEmpty()) {
                            Toast.makeText(BookingsActivity.this, "Ο πελάτης δεν έχει κρατήσεις.", Toast.LENGTH_SHORT).show();
                        }

                    } else {
                        // Αν δεν υπάρχει φίλτρο (π.χ. πατήσαμε "Όλες οι Κρατήσεις" από την Αρχική), τα δείχνουμε όλα!
                        BookingAdapter adapter = new BookingAdapter(allBookings);
                        recyclerView.setAdapter(adapter);
                    }
                    // --- ΤΕΛΟΣ ΝΕΟΥ ΚΩΔΙΚΑ ---

                } else {
                    Toast.makeText(BookingsActivity.this, "Αποτυχία φόρτωσης κρατήσεων", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<BookingDetail>> call, Throwable t) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
                Toast.makeText(BookingsActivity.this, "Σφάλμα: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}