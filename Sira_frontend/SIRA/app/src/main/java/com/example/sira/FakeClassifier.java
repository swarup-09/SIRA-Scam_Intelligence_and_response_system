package com.example.sira;

public class FakeClassifier {

    public static boolean isSpam(String message) {

        if (message == null) return false;

        message = message.toLowerCase();

        // 🔥 Strong spam keywords
        String[] spamKeywords = {
                "kyc", "verify", "account blocked", "suspended",
                "click", "link", "http", "www",
                "lottery", "won", "prize", "winner",
                "urgent", "act now", "limited offer",
                "bank", "otp", "credit", "loan",
                "free", "reward", "gift",
                "update now", "expire today"
        };

        int score = 0;

        for (String word : spamKeywords) {
            if (message.contains(word)) {
                score++;
            }
        }

        // 🔥 Detect suspicious patterns
        if (message.matches(".*\\d{10,}.*")) score++; // long numbers
        if (message.contains("http")) score += 2;     // strong signal
        if (message.contains("otp")) score += 2;

        // 🔥 FINAL DECISION
        return score >= 2;
    }
}