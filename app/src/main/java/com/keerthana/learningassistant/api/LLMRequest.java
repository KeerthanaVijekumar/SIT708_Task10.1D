package com.keerthana.learningassistant.api;

import java.util.List;

public class LLMRequest {

    public String model;
    public List<Message> messages;

    public LLMRequest(String model, List<Message> messages) {
        this.model = model;
        this.messages = messages;
    }

    public static class Message {
        public String role;
        public String content;

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
}