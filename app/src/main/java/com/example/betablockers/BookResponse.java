package com.example.betablockers;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class BookResponse {
    @SerializedName("docs")
    public List<Doc> docs;

    public static class Doc {
        @SerializedName("title")
        public String title;

        @SerializedName("author_name")
        public List<String> authorName;

        @SerializedName("cover_i")
        public Integer coverI;

        @SerializedName("key")
        public String key;

        @SerializedName("number_of_pages_median")
        public Integer pages;

        public Book toBook() {
            Book book = new Book(title, getAuthor(), Book.STATUS_WANT, "", getCoverUrl());
            book.sourceId = key;
            book.totalPages = pages != null ? pages : 0;
            return book;
        }

        public String getAuthor() {
            if (authorName != null && !authorName.isEmpty()) {
                return authorName.get(0);
            }
            return "Unknown Author";
        }

        public String getCoverUrl() {
            if (coverI != null) {
                return "https://covers.openlibrary.org/b/id/" + coverI + "-M.jpg";
            }
            return null;
        }
    }
}
