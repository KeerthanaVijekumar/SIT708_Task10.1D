package com.keerthana.learningassistant.api;

import java.util.List;

public class LLMResponse {

    public List<Choice> choices;

    public static class Choice {
        public Message message;
    }

    public static class Message {
        public String content;
    }

    public String getResponseText() {
        if (choices != null && !choices.isEmpty()) {
            Choice choice = choices.get(0);
            if (choice.message != null && choice.message.content != null) {
                return choice.message.content;
            }
        }
        return "No response received.";
    }
}