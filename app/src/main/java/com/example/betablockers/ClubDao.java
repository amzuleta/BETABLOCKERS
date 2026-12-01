package com.example.betablockers;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface ClubDao {
    @Insert
    void insert(Club club);

    @Query("SELECT * FROM clubs")
    List<Club> getAllClubs();

    @Query("SELECT * FROM clubs WHERE id = :clubId")
    Club getClubById(int clubId);

    @Insert
    void insertComment(Comment comment);

    @Query("SELECT * FROM comments WHERE clubId = :clubId ORDER BY timestamp ASC")
    List<Comment> getCommentsForClub(int clubId);

    @Query("SELECT COUNT(*) FROM comments WHERE author = :username")
    int getCommentCountByUser(String username);

    @Query("DELETE FROM clubs")
    void deleteAll();

    @androidx.room.Delete
    void delete(Club club);
}
