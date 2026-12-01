package com.example.betablockers;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "memberships",
        indices = {@Index(value = {"clubId", "username"}, unique = true)})
public class Membership {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int clubId;
    public String username;
    public long joinedAt;

    public Membership(int clubId, String username, long joinedAt) {
        this.clubId = clubId;
        this.username = username;
        this.joinedAt = joinedAt;
    }
}
