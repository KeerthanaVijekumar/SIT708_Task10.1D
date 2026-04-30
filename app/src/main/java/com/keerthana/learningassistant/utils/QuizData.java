package com.keerthana.learningassistant.utils;

import com.keerthana.learningassistant.model.Question;
import java.util.ArrayList;
import java.util.List;

public class QuizData {

    // SEAL-style Mathematics questions
    public static List<Question> getMathsQuestions() {
        List<Question> questions = new ArrayList<>();

        questions.add(new Question(
                "A train travels 240 km in 3 hours. What is its average speed?",
                new String[]{"60 km/h", "80 km/h", "90 km/h", "120 km/h"},
                1
        ));

        questions.add(new Question(
                "What is 15% of 200?",
                new String[]{"25", "30", "35", "40"},
                1
        ));

        questions.add(new Question(
                "If a rectangle has a length of 12 cm and width of 7 cm, what is its area?",
                new String[]{"72 cm²", "84 cm²", "96 cm²", "76 cm²"},
                1
        ));

        questions.add(new Question(
                "A shop sells apples for $2.50 each. How much do 6 apples cost?",
                new String[]{"$12.00", "$13.50", "$15.00", "$14.50"},
                2
        ));

        questions.add(new Question(
                "What is the next number in the sequence: 3, 6, 12, 24, ___?",
                new String[]{"36", "42", "48", "30"},
                2
        ));

        return questions;
    }

    // SEAL-style Reasoning questions
    public static List<Question> getReasoningQuestions() {
        List<Question> questions = new ArrayList<>();

        questions.add(new Question(
                "What comes next in the pattern: 2, 4, 8, 16, ___?",
                new String[]{"24", "28", "32", "30"},
                2
        ));

        questions.add(new Question(
                "If all Bloops are Razzles and all Razzles are Lazzles, are all Bloops definitely Lazzles?",
                new String[]{"Yes", "No", "Maybe", "Cannot tell"},
                0
        ));

        questions.add(new Question(
                "Which shape has the most sides: Triangle, Pentagon, Hexagon, or Square?",
                new String[]{"Triangle", "Square", "Pentagon", "Hexagon"},
                3
        ));

        questions.add(new Question(
                "A clock shows 3:15. What is the angle between the hour and minute hands?",
                new String[]{"7.5°", "52.5°", "90°", "45°"},
                1
        ));

        questions.add(new Question(
                "If you rearrange the letters 'CIFAIPC', you get the name of a/an?",
                new String[]{"Country", "Animal", "Ocean", "City"},
                2
        ));

        return questions;
    }
}