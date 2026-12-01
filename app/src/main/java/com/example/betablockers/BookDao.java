package com.example.betablockers;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface BookDao {
    @Insert
    long insert(Book book);

    @Update
    void update(Book book);

    @Delete
    void delete(Book book);

    @Query("SELECT * FROM books WHERE username = :username AND status = :status ORDER BY dateAdded DESC")
    List<Book> getBooksByStatus(String username, String status);

    @Query("SELECT * FROM books WHERE username = :username")
    List<Book> getAllUserBooks(String username);

    @Query("SELECT COUNT(*) FROM books WHERE username = :username AND status = 'COMPLETED' AND dateCompleted >= :since")
    int countCompletedSince(String username, long since);

    @Query("SELECT * FROM books WHERE username = :username AND status = 'COMPLETED' ORDER BY dateCompleted DESC")
    List<Book> getCompleted(String username);

    /** Finds a book already on this user's shelves, by Open Library key or by title + author. */
    @Query("SELECT * FROM books WHERE username = :username AND ((:sourceId IS NOT NULL AND sourceId = :sourceId) OR (LOWER(title) = LOWER(:title) AND LOWER(author) = LOWER(:author))) LIMIT 1")
    Book findExisting(String username, String sourceId, String title, String author);
}
