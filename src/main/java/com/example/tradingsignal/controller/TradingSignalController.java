package com.example.tradingsignal.controller;

import com.example.tradingsignal.dto.CreateSignalRequest;
import com.example.tradingsignal.dto.SignalResponse;
import com.example.tradingsignal.service.TradingSignalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/signals")
@RequiredArgsConstructor
public class TradingSignalController {

    private final TradingSignalService service;

    @PostMapping
    public SignalResponse createSignal(@Valid @RequestBody CreateSignalRequest request) {
        return service.createSignal(request);
    }

    @GetMapping
    public List<SignalResponse> getAllSignals() {
        return service.getAllSignals();
    }

    @GetMapping("/{id}")
    public SignalResponse getSignalById(@PathVariable Long id) {
        return service.getSignalById(id);
    }

    @DeleteMapping("/{id}")
    public void deleteSignal(@PathVariable Long id) {
        service.deleteSignal(id);
    }
}