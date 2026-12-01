package com.example.betablockers;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface OpenLibraryApi {

    String FIELDS = "fields=key,title,author_name,cover_i,number_of_pages_median";

    @GET("search.json?" + FIELDS)
    Call<BookResponse> searchBooks(@Query("q") String query);

    @GET("search.json?" + FIELDS)
    Call<BookResponse> searchBooks(@Query("q") String query, @Query("limit") int limit);

    @GET("search.json?" + FIELDS)
    Call<BookResponse> findBook(@Query("title") String title, @Query("author") String author, @Query("limit") int limit);
}
