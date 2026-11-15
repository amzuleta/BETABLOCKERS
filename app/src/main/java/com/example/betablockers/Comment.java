package com.example.betablockers;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "comments")
public class Comment {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int clubId;
    public String author;
    public String body;
    public long timestamp;

    public Comment(int clubId, String author, String body, long timestamp) {
        this.clubId = clubId;
        this.author = author;
        this.body = body;
        this.timestamp = timestamp;
    }
}
