package com.example.smartbookingapp;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import android.content.Context;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.io.IOException;

public class RetrofitClient {

    private static final String BASE_URL = "http://10.0.2.2:8080/"; // Το 10.0.2.2 είναι το localhost για τον Android Emulator
    private static Retrofit retrofit = null;

    // Πλέον χρειαζόμαστε το Context για να διαβάσουμε το SharedPreferences
    public static Retrofit getClient(Context context) {
        if (retrofit == null) {

            TokenManager tokenManager = new TokenManager(context);

            // Φτιάχνουμε τον Παρεμβολέα (Interceptor)
            OkHttpClient client = new OkHttpClient.Builder().addInterceptor(new Interceptor() {
                @Override
                public Response intercept(Chain chain) throws IOException {
                    Request.Builder requestBuilder = chain.request().newBuilder();

                    // Αν υπάρχει σωσμένο Token, βάλτο στο Header!
                    String token = tokenManager.getToken();
                    if (token != null) {
                        requestBuilder.addHeader("Authorization", "Bearer " + token);
                    }

                    return chain.proceed(requestBuilder.build());
                }
            }).build();

            // Χτίζουμε το Retrofit
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client) // Προσθέτουμε τον έξυπνο client
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
}