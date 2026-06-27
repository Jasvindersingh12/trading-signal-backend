package com.example.tradingsignal.client;

import com.example.tradingsignal.dto.BinancePriceResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Component
public class BinanceClient {

    private final RestClient restClient;

    public BinanceClient() {
        this.restClient = RestClient.create("https://api.binance.com");
    }

    public BigDecimal getCurrentPrice(String symbol) {

        BinancePriceResponse response = restClient.get()
                .uri("/api/v3/ticker/price?symbol={symbol}", symbol)
                .retrieve()
                .body(BinancePriceResponse.class);

        if (response == null || response.getPrice() == null) {
            throw new RuntimeException("Unable to fetch price from Binance");
        }

        return new BigDecimal(response.getPrice());
    }
}