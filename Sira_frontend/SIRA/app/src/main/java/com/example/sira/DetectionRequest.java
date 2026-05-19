package com.example.sira;

import java.util.ArrayList;
import java.util.List;

public class DetectionRequest {
    String text;
    List<Object> conversationHistory = new ArrayList<>();
    Metrics behavioral_metrics;

    public DetectionRequest(String text) {
        this.text = text;
        this.behavioral_metrics = new Metrics();
    }

    public static class Metrics {
        int typing_speed_wpm = 40;
        boolean is_copy_pasted = true;
        String sender_id = "user_1";
    }
}
