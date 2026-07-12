package com.example.smartbookingapp;

import java.util.Map;

public class BookingDetail {
    private Integer id;
    private Booking booking;

    private Map<String, Object> preferences;
    private Map<String, Object> diagnosticsNotes;

    // Getters
    public Integer getId() { return id; }
    public Booking getBooking() { return booking; }
    public Map<String, Object> getPreferences() { return preferences; }
    public Map<String, Object> getDiagnosticsNotes() { return diagnosticsNotes; }
}