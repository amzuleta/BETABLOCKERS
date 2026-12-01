package com.example.betablockers;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {User.class, Book.class, Club.class, Comment.class}, version = 7)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;

    public abstract UserDao userDao();
    public abstract BookDao bookDao();
    public abstract ClubDao clubDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "bookmarked_db")
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries() // Note: For a real app, use background threads. For this checkpoint, main thread is simpler to implement.
                    .build();
        }
        return instance;
    }
}
