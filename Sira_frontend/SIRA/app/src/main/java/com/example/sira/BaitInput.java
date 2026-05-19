package com.example.sira;

import java.util.List;

public class BaitInput {
    public List<Message> conversationHistory;
    public String detectedScamType;
    public String victimPersona;

    public BaitInput(List<Message> conversationHistory, String detectedScamType, String victimPersona) {
        this.conversationHistory = conversationHistory;
        this.detectedScamType = detectedScamType;
        this.victimPersona = victimPersona;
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
