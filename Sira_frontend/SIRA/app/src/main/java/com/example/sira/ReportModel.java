package com.example.sira;

public class ReportModel {

    private String target;
    private String scamMessage;
    private String riskLevel;
    private String date;
    private String scamType;

    public ReportModel(String target,
                       String scamMessage,
                       String riskLevel,
                       String date,
                       String scamType) {

        this.target = target;
        this.scamMessage = scamMessage;
        this.riskLevel = riskLevel;
        this.date = date;
        this.scamType = scamType;
    }

    public String getTarget() {
        return target;
    }

    public String getScamMessage() {
        return scamMessage;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public String getDate() {
        return date;
    }

    public String getScamType() {
        return scamType;
    }
}