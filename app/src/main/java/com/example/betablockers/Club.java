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
    public String currentChapter;
    public String createdBy;

    public Club(String name, String currentlyReadingTitle, String currentlyReadingAuthor,
                String currentlyReadingCover, String currentChapter, String createdBy) {
        this.name = name;
        this.currentlyReadingTitle = currentlyReadingTitle;
        this.currentlyReadingAuthor = currentlyReadingAuthor;
        this.currentlyReadingCover = currentlyReadingCover;
        this.currentChapter = currentChapter;
        this.createdBy = createdBy;
    }
}
