package com.example.smartbookingapp;

public class Booking {
    private Integer id;
    private User user;
    private Service service;
    private String bookingDatetime;
    private String status;

    // Getters
    public Integer getId() { return id; }
    public User getUser() { return user; }
    public Service getService() { return service; }
    public String getBookingDatetime() { return bookingDatetime; }
    public String getStatus() { return status; }
}