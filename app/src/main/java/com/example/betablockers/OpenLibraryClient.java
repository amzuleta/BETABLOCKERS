package com.example.betablockers;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class OpenLibraryClient {

    private static OpenLibraryApi api;

    private OpenLibraryClient() {}

    public static synchronized OpenLibraryApi api() {
        if (api == null) {
            api = new Retrofit.Builder()
                    .baseUrl("https://openlibrary.org/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(OpenLibraryApi.class);
        }
        return api;
    }
}
