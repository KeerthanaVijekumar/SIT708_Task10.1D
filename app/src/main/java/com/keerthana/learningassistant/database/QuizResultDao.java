package com.keerthana.learningassistant.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.keerthana.learningassistant.model.QuizResult;
import java.util.List;

@Dao
public interface QuizResultDao {

    @Insert
    void insertResult(QuizResult result);

    @Query("SELECT * FROM quiz_results WHERE userId = :userId ORDER BY dateTaken DESC")
    List<QuizResult> getResultsForUser(int userId);

    @Query("SELECT * FROM quiz_results WHERE userId = :userId ORDER BY dateTaken DESC LIMIT 5")
    List<QuizResult> getRecentResults(int userId);
}