package com.example.smartbookingapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Map;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    private static final int SERVICE_DOCTOR = 1;
    private static final int SERVICE_RESTAURANT = 2;
    private static final int SERVICE_HOTEL = 3;
    private static final int SERVICE_MECHANIC = 4;

    private final List<BookingDetail> bookingList;

    public BookingAdapter(List<BookingDetail> bookingList) {
        this.bookingList = bookingList;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        BookingDetail detail = bookingList.get(position);
        Booking booking = detail.getBooking();

        String dateTime = (booking.getBookingDatetime() != null)
                ? booking.getBookingDatetime().replace("T", "  -  ")
                : "";
        holder.textDate.setText("📅 " + dateTime);

        int serviceId = (booking.getService() != null) ? booking.getService().getId() : 0;
        String icon = "📅";
        String finalTitle = (booking.getService() != null && booking.getService().getName() != null)
                ? booking.getService().getName()
                : "Ραντεβού";

        if (serviceId == SERVICE_DOCTOR) {
            icon = "🩺";
            finalTitle = resolveDoctorTitle(detail.getPreferences());
        } else if (serviceId == SERVICE_RESTAURANT) {
            icon = "🍽️";
            finalTitle = "Κράτηση Εστιατορίου";
        } else if (serviceId == SERVICE_HOTEL) {
            icon = "🏨";
            finalTitle = "Κράτηση Δωματίου";
        } else if (serviceId == SERVICE_MECHANIC) {
            icon = "🚗";
            finalTitle = "Ραντεβού Συνεργείου";
        }

        holder.txtServiceName.setText(icon + " " + finalTitle);

        String customerName = (booking.getUser() != null)
                ? booking.getUser().getFirstName() + " " + booking.getUser().getLastName()
                : "Άγνωστος Πελάτης";
        holder.textCustomer.setText("👤 " + customerName);

        StringBuilder notesBuilder = new StringBuilder("Σημειώσεις / Λεπτομέρειες:\n");

        appendMapEntries(notesBuilder, detail.getDiagnosticsNotes());
        appendMapEntries(notesBuilder, detail.getPreferences());

        if (notesBuilder.toString().equals("Σημειώσεις / Λεπτομέρειες:\n")) {
            notesBuilder.append("Δεν υπάρχουν επιπλέον πληροφορίες.");
        }

        holder.textNotes.setText(notesBuilder.toString().trim());
    }

    private String resolveDoctorTitle(Map<String, Object> preferences) {
        if (preferences != null && preferences.get("doctor_specialty") != null) {
            String specialty = preferences.get("doctor_specialty").toString().trim();
            switch (specialty) {
                case "Καρδιολόγος": return "Καρδιολογική Εξέταση";
                case "Παιδίατρος": return "Παιδιατρική Εξέταση";
                case "Παθολόγος": return "Παθολογική Εξέταση";
                case "Ουρολόγος": return "Ουρολογική Εξέταση";
                case "Ψυχολόγος": return "Ψυχολογική Συνεδρία";
                case "Γυναικολόγος": return "Γυναικολογική Εξέταση";
                default: return "Ιατρικό Ραντεβού";
            }
        }
        return "Ιατρικό Ραντεβού";
    }

    private void appendMapEntries(StringBuilder builder, Map<String, Object> map) {
        if (map != null && !map.isEmpty()) {
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                builder.append("• ")
                        .append(translateKey(entry.getKey()))
                        .append(": ")
                        .append(translateValue(entry.getValue()))
                        .append("\n");
            }
        }
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    public BookingDetail getBookingAt(int position) {
        return bookingList.get(position);
    }

    public void removeBooking(int position) {
        bookingList.remove(position);
        notifyItemRemoved(position);
    }

    public static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView txtServiceName;
        TextView textDate;
        TextView textCustomer;
        TextView textNotes;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            textDate = itemView.findViewById(R.id.text_booking_date);
            textCustomer = itemView.findViewById(R.id.text_customer_name);
            textNotes = itemView.findViewById(R.id.text_dynamic_notes);
            txtServiceName = itemView.findViewById(R.id.text_service_name);
        }
    }

    private String translateKey(String key) {
        switch (key) {
            case "customer_phone": return "Τηλέφωνο Πελάτη";
            case "selected_professional": return "Επιλεγμένος Επαγγελματίας";
            case "doctor_specialty": return "Ειδικότητα Γιατρού";
            case "blood_pressure": return "Αρτηριακή Πίεση";
            case "heart_rate": return "Καρδιακός Ρυθμός";
            case "symptoms": return "Συμπτώματα";
            case "prescription": return "Συνταγογράφηση";
            case "doctor_gender_pref": return "Προτίμηση Φύλου Γιατρού";
            case "needs_wheelchair": return "Χρήση Αμαξιδίου";
            case "urgent": return "Επείγον περιστατικό";
            case "contact_method": return "Τρόπος Επικοινωνίας";
            case "allergies": return "Αλλεργίες";
            case "special_event": return "Ειδική Εκδήλωση";
            case "table_location": return "Επιλογή Τραπεζιού";
            case "high_chair_needed": return "Παιδικό Καρεκλάκι";
            case "smoking": return "Χώρος Καπνιζόντων";
            case "source": return "Πηγή Κράτησης";
            case "special_request": return "Ειδική Απαίτηση";
            case "guests": return "Αριθμός Ατόμων";
            case "room_type": return "Τύπος Δωματίου";
            case "car_problem": return "Πρόβλημα Οχήματος";
            case "notes":
            case "general_notes": return "Γενικές Σημειώσεις";
            case "stay_duration": return "Διανυκτερεύσεις";
            default: return key;
        }
    }

    private String translateValue(Object value) {
        if (value == null) return "";
        String valStr = value.toString();

        switch (valStr) {
            case "true": return "Ναι";
            case "false": return "Όχι";
            case "male": return "Άνδρας";
            case "female": return "Γυναίκα";
            case "window": return "Δίπλα στο παράθυρο";
            case "Website": return "Από την Ιστοσελίδα";
            default: return valStr;
        }
    }
}