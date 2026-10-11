package com.example.smartbookingapp;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Body;
import retrofit2.http.Path;

public interface ApiService {

    //postman to xreiazomaste
    @GET("users")
    Call<List<User>> getAllUsers();

    @POST("users")
    Call<User> createUser(@Body User user);

    @GET("booking-details")
    Call<List<BookingDetail>> getAllBookingDetails();

    // Εντολή διαγραφής μιας κράτησης βάσει του ID της
    @DELETE("bookings/{id}")
    Call<Void> deleteBooking(@Path("id") int id);

    // Εντολή διαγραφής ενός χρήστη βάσει του ID του
    @DELETE("users/{id}")
    Call<Void> deleteUser(@Path("id") int id);

    @POST("/auth/login")
    Call<LoginResponse> loginUser(@Body LoginRequest request);

}
