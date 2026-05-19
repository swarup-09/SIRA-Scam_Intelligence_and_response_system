package com.example.sira;

public class ChatMessage {
    private String text;
    private boolean isOutgoing;
    private long timestamp; // millis since epoch

    public ChatMessage(String text, boolean isOutgoing) {
        this.text = text;
        this.isOutgoing = isOutgoing;
        this.timestamp = System.currentTimeMillis(); 
    }

    public ChatMessage(String text, boolean isOutgoing, long timestamp) {
        this.text = text;
        this.isOutgoing = isOutgoing;
        this.timestamp = timestamp;
    }

    public String getText() { return text; }
    public boolean isOutgoing() { return isOutgoing; }

    /** Returns the stored timestamp in millis, or 0 for old messages that
     *  pre-date this field (Gson defaults unset long fields to 0). */
    public long getTimestamp() { return timestamp; }
}