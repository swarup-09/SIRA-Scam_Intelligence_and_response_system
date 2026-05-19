package com.example.sira;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface SiraApiService {
    @POST("/api/v1/advanced_detect")
    Call<DetectionResponse> detectScam(@Body DetectionRequest request);

    @POST("/api/v1/generate_agentic_bait")
    Call<BaitOutput> generateBait(@Body BaitInput request);

    @POST("/api/v1/extract_intelligence")
    Call<ExtractionOutput> extractIntelligence(@Body ExtractionInput request);

    @POST("/api/v1/generate_report")
    Call<ReportOutput> generateReport(@Body ReportInput request);
}
