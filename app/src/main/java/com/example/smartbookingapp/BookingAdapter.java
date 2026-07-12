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

    private List<BookingDetail> bookingList;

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

        holder.textDate.setText("📅 " + booking.getBookingDatetime().replace("T", "  -  "));
// Παίρνουμε το αληθινό όνομα της υπηρεσίας από τη Βάση Δεδομένων
        String serviceName = detail.getBooking().getService().getName();


        int serviceId = detail.getBooking().getService().getId();

        String icon = "📅";
        String finalTitle = detail.getBooking().getService().getName(); // Κρατάμε το όνομα της βάσης για αρχή

        // --- ΕΞΥΠΝΗ ΜΕΤΟΝΟΜΑΣΙΑ ΑΝΑΛΟΓΑ ΜΕ ΤΗΝ ΥΠΗΡΕΣΙΑ ---
        if (serviceId == 1) {
            icon = "🩺";
            finalTitle = "Ιατρικό Ραντεβού"; // Προεπιλογή αν δεν βρεθεί ειδικότητα

            // Διαβάζουμε τις σημειώσεις για να δούμε τι γιατρό διάλεξε!
            if (detail.getPreferences() != null) {
                String prefsStr = detail.getPreferences().toString();
                if (prefsStr.contains("Καρδιολόγος")) finalTitle = "Καρδιολογική Εξέταση";
                else if (prefsStr.contains("Παιδίατρος")) finalTitle = "Παιδιατρική Εξέταση";
                else if (prefsStr.contains("Παθολόγος")) finalTitle = "Παθολογική Εξέταση";
                else if (prefsStr.contains("Ουρολόγος")) finalTitle = "Ουρολογική Εξέταση";
                else if (prefsStr.contains("Ψυχολόγος")) finalTitle = "Ψυχολογική Συνεδρία";
                else if (prefsStr.contains("Γυναικολόγος")) finalTitle = "Γυναικολογική Εξέταση";
            }
        }
        else if (serviceId == 2) {
            icon = "🍽️";
            finalTitle = "Κράτηση Εστιατορίου"; // Διορθώνει τυχόν λάθος όνομα στη βάση
        }
        else if (serviceId == 3) {
            icon = "🏨";
            finalTitle = "Κράτηση Δωματίου";
        }
        else if (serviceId == 4) {
            icon = "🚗";
            finalTitle = "Ραντεβού Συνεργείου";
        }

        // Ενώνουμε το εικονίδιο με τον έξυπνο τίτλο και το εμφανίζουμε!
        holder.txtServiceName.setText(icon + " " + finalTitle);
        holder.textCustomer.setText("👤 " + booking.getUser().getFirstName() + " " + booking.getUser().getLastName());

        StringBuilder notesBuilder = new StringBuilder("Σημειώσεις / Λεπτομέρειες:\n");

        if (detail.getDiagnosticsNotes() != null && !detail.getDiagnosticsNotes().isEmpty()) {
            for (Map.Entry<String, Object> entry : detail.getDiagnosticsNotes().entrySet()) {
                notesBuilder.append("• ")
                        .append(translateKey(entry.getKey()))
                        .append(": ")
                        .append(translateValue(entry.getValue()))
                        .append("\n");
            }
        }

        if (detail.getPreferences() != null && !detail.getPreferences().isEmpty()) {
            for (Map.Entry<String, Object> entry : detail.getPreferences().entrySet()) {
                notesBuilder.append("• ")
                        .append(translateKey(entry.getKey()))
                        .append(": ")
                        .append(translateValue(entry.getValue()))
                        .append("\n");
            }
        }

        if (notesBuilder.toString().equals("Σημειώσεις / Λεπτομέρειες:\n")) {
            notesBuilder.append("Δεν υπάρχουν επιπλέον πληροφορίες.");
        }

        holder.textNotes.setText(notesBuilder.toString());
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }



    // Μας επιστρέφει το ραντεβού που βρίσκεται σε μια συγκεκριμένη θέση
    public BookingDetail getBookingAt(int position) {
        return bookingList.get(position);
    }

    // Διαγράφει το ραντεβού από τη μνήμη της συσκευής και ανανεώνει τα γραφικά
    public void removeBooking(int position) {
        bookingList.remove(position);
        notifyItemRemoved(position);
    }


    public static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView txtServiceName;
        TextView textDate, textService, textCustomer, textNotes;
        TextView txtUserName;
        TextView txtDetails;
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
            case "general_notes": return "Γενικές Σημειώσεις";
            case "stay_duration": return "Διανυκτερεύσεις";
            case "doctor_specialty": return "Ειδικότητα Γιατρού"; // ΝΕΑ ΓΡΑΜΜΗ!
            // ----------------------------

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