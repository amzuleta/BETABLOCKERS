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
