package com.example.betablockers;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "books")
public class Book {
    public static final String STATUS_READING = "READING";
    public static final String STATUS_WANT = "WANT_TO_READ";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_DNF = "DNF";

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String title;
    public String author;
    public String status;
    public String username;
    public String coverResource;

    public String sourceId;
    public int totalPages;
    public int currentPage;
    public long dateAdded;
    public long dateCompleted;

    public Book(String title, String author, String status, String username, String coverResource) {
        this.title = title;
        this.author = author;
        this.status = status;
        this.username = username;
        this.coverResource = coverResource;
        this.dateAdded = System.currentTimeMillis();
    }

    public static Book copyForUser(Book source, String username, String status) {
        Book b = new Book(source.title, source.author, status, username, source.coverResource);
        b.sourceId = source.sourceId;
        b.totalPages = source.totalPages;
        return b;
    }

    public int progressPercent() {
        if (totalPages <= 0) return -1;
        int pct = (int) Math.round(100.0 * currentPage / totalPages);
        return Math.max(0, Math.min(100, pct));
    }

    public static String statusLabel(String status) {
        if (STATUS_READING.equals(status)) return "Reading";
        if (STATUS_WANT.equals(status)) return "Want to read";
        if (STATUS_COMPLETED.equals(status)) return "Completed";
        if (STATUS_DNF.equals(status)) return "DNF";
        return status;
    }
}
