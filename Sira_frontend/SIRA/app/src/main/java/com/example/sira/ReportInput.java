package com.example.sira;

import java.util.List;
import java.util.Map;

public class ReportInput {
    public String scam_type;
    public Map<String, List<String>> extracted_data;
    public int graph_connections_found;

    public ReportInput(String scam_type, Map<String, List<String>> extracted_data, int graph_connections_found) {
        this.scam_type = scam_type;
        this.extracted_data = extracted_data;
        this.graph_connections_found = graph_connections_found;
    }
}
