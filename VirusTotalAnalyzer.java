package com.smishing;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

public class VirusTotalAnalyzer {
    private final String apiKey;
    private final HttpClient httpClient;

    public VirusTotalAnalyzer(String apiKey) {
        this.apiKey = apiKey;
        this.httpClient = HttpClient.newHttpClient();
    }

    public JsonObject analyzeUrl(String url) {
        try {
            // Step 1: Submit URL for analysis
            String encodedUrl = URLEncoder.encode(url, StandardCharsets.UTF_8);
            HttpRequest postRequest = HttpRequest.newBuilder()
                    .uri(new URI("https://www.virustotal.com/api/v3/urls"))
                    .header("x-apikey", apiKey)
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString("url=" + encodedUrl))
                    .build();

            HttpResponse<String> postResponse = httpClient.send(postRequest, HttpResponse.BodyHandlers.ofString());
            JsonObject postJson = JsonParser.parseString(postResponse.body()).getAsJsonObject();
            String analysisId = postJson.getAsJsonObject("data").get("id").getAsString();

            // Step 2: Retrieve the analysis report
            for (int i = 0; i < 5; i++) {
                TimeUnit.SECONDS.sleep(2); // Wait 2 seconds between retries
                HttpRequest getRequest = HttpRequest.newBuilder()
                        .uri(new URI("https://www.virustotal.com/api/v3/analyses/" + analysisId))
                        .header("x-apikey", apiKey)
                        .build();

                HttpResponse<String> getResponse = httpClient.send(getRequest, HttpResponse.BodyHandlers.ofString());
                JsonObject getJson = JsonParser.parseString(getResponse.body()).getAsJsonObject();
                String status = getJson.getAsJsonObject("data").getAsJsonObject("attributes").get("status").getAsString();

                if (status.equals("completed")) {
                    return getJson;
                }
            }
        } catch (Exception e) {
            System.err.println("Error during VirusTotal analysis: " + e.getMessage());
        }
        return null;
    }
}
