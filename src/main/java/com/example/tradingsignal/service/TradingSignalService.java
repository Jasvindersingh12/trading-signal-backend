package com.example.tradingsignal.service;

import com.example.tradingsignal.dto.CreateSignalRequest;
import com.example.tradingsignal.dto.SignalResponse;

import java.util.List;

public interface TradingSignalService {

    SignalResponse createSignal(CreateSignalRequest request);

    List<SignalResponse> getAllSignals();

    SignalResponse getSignalById(Long id);

    void deleteSignal(Long id);
}