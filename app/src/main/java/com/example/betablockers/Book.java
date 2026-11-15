package com.example.betablockers;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "books")
public class Book {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String title;
    public String author;
    public String status; // "READING", "WANT_TO_READ", "COMPLETED", "DNF"
    public String username; // Associated user
    public String coverResource; // String identifier for drawable or URL

    public Book(String title, String author, String status, String username, String coverResource) {
        this.title = title;
        this.author = author;
        this.status = status;
        this.username = username;
        this.coverResource = coverResource;
    }
}