package com.example.sira;

import com.google.gson.annotations.SerializedName;

public class ReportOutput {
    @SerializedName("briefing_title")
    public String briefingTitle;
    
    @SerializedName("executive_summary")
    public String executiveSummary;
    
    @SerializedName("actionable_intelligence")
    public String actionableIntelligence;
}
