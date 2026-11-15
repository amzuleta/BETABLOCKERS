package com.example.betablockers;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "clubs")
public class Club {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public String currentlyReadingTitle;
    public String currentlyReadingAuthor;
    public String currentlyReadingCover;
    public int memberCount;
    public String currentChapter;

    public Club(String name, String currentlyReadingTitle, String currentlyReadingAuthor, String currentlyReadingCover, int memberCount, String currentChapter) {
        this.name = name;
        this.currentlyReadingTitle = currentlyReadingTitle;
        this.currentlyReadingAuthor = currentlyReadingAuthor;
        this.currentlyReadingCover = currentlyReadingCover;
        this.memberCount = memberCount;
        this.currentChapter = currentChapter;
    }
}
