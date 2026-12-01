package com.example.betablockers;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface BookDao {
    @Insert
    void insert(Book book);

    @Update
    void update(Book book);

    @androidx.room.Delete
    void delete(Book book);

    @Query("SELECT * FROM books WHERE username = :username AND status = :status")
    List<Book> getBooksByStatus(String username, String status);

    @Query("SELECT * FROM books WHERE username = :username")
    List<Book> getAllUserBooks(String username);
}