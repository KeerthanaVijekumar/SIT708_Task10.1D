package com.keerthana.learningassistant.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "quiz_results")
public class QuizResult {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int userId;
    public String topic;
    public int score;
    public int totalQuestions;
    public long dateTaken; // stored as timestamp

    public QuizResult(int userId, String topic, int score, int totalQuestions, long dateTaken) {
        this.userId = userId;
        this.topic = topic;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.dateTaken = dateTaken;
    }
}