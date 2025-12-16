package com.tradingbot;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.json.JSONObject;

public class CryptoService {

    private String apiKey = "";
    private String secretKey = "";
    private final HttpClient httpClient;

    public CryptoService() {
        this.httpClient = HttpClient.newHttpClient();
    }

    // 1. New method to set keys dynamically from the UI
    public void setKeys(String newApiKey, String newSecretKey) {
        this.apiKey = newApiKey;
        this.secretKey = newSecretKey;
        System.out.println("Keys updated successfully!");
    }

    public double getPrice(String symbol) {
   
        String pair = symbol.toUpperCase().endsWith("USDT") ? symbol.toUpperCase() : symbol.toUpperCase() + "USDT";
        String url = "https://api.binance.com/api/v3/ticker/price?symbol=" + pair;

        try {
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET();

            
            if (!apiKey.isEmpty()) {
                requestBuilder.header("X-MBX-APIKEY", apiKey);
            }

            HttpResponse<String> response = httpClient.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());
            JSONObject json = new JSONObject(response.body());
            
            if (json.has("price")) {
                return json.getDouble("price");
            } else {
                return 0.0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
    }
}