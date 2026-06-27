package com.example.tradingsignal.dto;

import lombok.Data;

@Data
public class BinancePriceResponse {

    private String symbol;
    private String price;
}