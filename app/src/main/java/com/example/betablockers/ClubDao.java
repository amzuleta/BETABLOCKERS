package com.example.betablockers;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface ClubDao {
    @Insert
    long insert(Club club);

    @Update
    void update(Club club);

    @Query("SELECT COUNT(*) FROM clubs")
    int countClubs();

    @Query("SELECT COUNT(*) FROM clubs WHERE createdBy = :username")
    int countClubsCreatedBy(String username);

    @Query("SELECT * FROM clubs WHERE id = :clubId")
    Club getClubById(int clubId);

    @Query("SELECT * FROM clubs WHERE name LIKE '%' || :query || '%' "
            + "OR currentlyReadingTitle LIKE '%' || :query || '%' "
            + "OR currentlyReadingAuthor LIKE '%' || :query || '%' ORDER BY name")
    List<Club> searchClubs(String query);


    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertMembership(Membership membership);

    /** Leaving a club only removes your membership; the club and its discussion stay for everyone else. */
    @Query("DELETE FROM memberships WHERE clubId = :clubId AND username = :username")
    void deleteMembership(int clubId, String username);

    @Query("SELECT clubs.* FROM clubs INNER JOIN memberships ON clubs.id = memberships.clubId "
            + "WHERE memberships.username = :username ORDER BY memberships.joinedAt")
    List<Club> getClubsForUser(String username);

    @Query("SELECT clubId FROM memberships WHERE username = :username")
    List<Integer> getClubIdsForUser(String username);

    @Query("SELECT username FROM memberships WHERE clubId = :clubId ORDER BY joinedAt")
    List<String> getMemberNames(int clubId);

    @Query("SELECT COUNT(*) FROM memberships WHERE clubId = :clubId")
    int countMembers(int clubId);

    // ---- comments ----

    @Insert
    void insertComment(Comment comment);

    @Query("SELECT * FROM comments WHERE clubId = :clubId ORDER BY timestamp ASC")
    List<Comment> getCommentsForClub(int clubId);

    @Query("SELECT COUNT(*) FROM comments WHERE author = :username")
    int getCommentCountByUser(String username);

    @Query("SELECT comments.clubId AS clubId, clubs.name AS clubName, comments.author AS author, "
            + "comments.body AS body, comments.timestamp AS timestamp "
            + "FROM comments INNER JOIN clubs ON clubs.id = comments.clubId "
            + "WHERE comments.clubId IN (SELECT clubId FROM memberships WHERE username = :username) "
            + "AND comments.author != :username "
            + "ORDER BY comments.timestamp DESC LIMIT :limit")
    List<ClubActivity> getRecentActivity(String username, int limit);

    class ClubActivity {
        public int clubId;
        public String clubName;
        public String author;
        public String body;
        public long timestamp;
    }
}
