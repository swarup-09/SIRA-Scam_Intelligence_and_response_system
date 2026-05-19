package com.example.sira;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ExtractionOutput {
    @SerializedName("extractedIntelligence")
    public ExtractedIntelligence extractedIntelligence;
    
    @SerializedName("zkp_hash")
    public String zkpHash;

    public static class ExtractedIntelligence {
        @SerializedName("upi_ids")
        public List<String> upiIds;
        
        @SerializedName("phone_numbers")
        public List<String> phoneNumbers;
        
        @SerializedName("named_entities")
        public List<String> namedEntities;
    }
}
