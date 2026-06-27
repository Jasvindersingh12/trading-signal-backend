package com.example.tradingsignal.service;

import com.example.tradingsignal.dto.CreateSignalRequest;
import com.example.tradingsignal.dto.SignalResponse;
import org.springframework.stereotype.Service;
import com.example.tradingsignal.exception.ResourceNotFoundException;
import com.example.tradingsignal.entity.TradingSignal;
import com.example.tradingsignal.enums.SignalStatus;
import com.example.tradingsignal.enums.Direction;
import com.example.tradingsignal.exception.BadRequestException;
import java.time.LocalDateTime;
import com.example.tradingsignal.client.BinanceClient;
import com.example.tradingsignal.repository.TradingSignalRepository;
import lombok.RequiredArgsConstructor;
import java.util.List;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.example.tradingsignal.enums.Direction;
import com.example.tradingsignal.enums.SignalStatus;
@RequiredArgsConstructor
@Service
public class TradingSignalServiceImpl implements TradingSignalService {

    private final TradingSignalRepository repository;
    private final BinanceClient binanceClient;

    private void updateSignalStatus(TradingSignal signal) {

        // Step 26: Final states never change
        if (signal.getStatus() != SignalStatus.OPEN) {
            return;
        }

        // Step 27: Check expiry
        if (LocalDateTime.now().isAfter(signal.getExpiryTime())) {
            signal.setStatus(SignalStatus.EXPIRED);
            repository.save(signal);
            return;
        }

        // Step 28: Get live price from Binance
        BigDecimal currentPrice = binanceClient.getCurrentPrice(signal.getSymbol());
        signal.setRealizedRoi(calculateROI(signal, currentPrice));
        // Step 29: BUY logic
        if (signal.getDirection() == Direction.BUY) {

            if (currentPrice.compareTo(signal.getTargetPrice()) >= 0) {
                signal.setStatus(SignalStatus.TARGET_HIT);
            } else if (currentPrice.compareTo(signal.getStopLoss()) <= 0) {
                signal.setStatus(SignalStatus.STOPLOSS_HIT);
            }
        }

        if (signal.getDirection() == Direction.SELL) {

            if (currentPrice.compareTo(signal.getTargetPrice()) <= 0) {
                signal.setStatus(SignalStatus.TARGET_HIT);
            } else if (currentPrice.compareTo(signal.getStopLoss()) >= 0) {
                signal.setStatus(SignalStatus.STOPLOSS_HIT);
            }
        }

        repository.save(signal);
    }
    @Override
    public SignalResponse createSignal(CreateSignalRequest request) {

        validateSignal(request);

        TradingSignal signal = new TradingSignal();

        signal.setSymbol(request.getSymbol());
        signal.setDirection(request.getDirection());
        signal.setEntryPrice(request.getEntryPrice());
        signal.setStopLoss(request.getStopLoss());
        signal.setTargetPrice(request.getTargetPrice());
        signal.setEntryTime(request.getEntryTime());
        signal.setExpiryTime(request.getExpiryTime());

        signal.setCreatedAt(LocalDateTime.now());
        signal.setStatus(SignalStatus.OPEN);
        signal.setRealizedRoi(null);

        TradingSignal savedSignal = repository.save(signal);

        return mapToResponse(savedSignal);
    }
    private void validateSignal(CreateSignalRequest request) {

        // BUY validation
        if (request.getDirection() == Direction.BUY) {

            if (request.getStopLoss().compareTo(request.getEntryPrice()) >= 0) {
                throw new BadRequestException(
                        "For BUY signal, Stop Loss must be less than Entry Price.");
            }

            if (request.getTargetPrice().compareTo(request.getEntryPrice()) <= 0) {
                throw new BadRequestException(
                        "For BUY signal, Target Price must be greater than Entry Price.");
            }
        }

        // SELL validation
        if (request.getDirection() == Direction.SELL) {

            if (request.getStopLoss().compareTo(request.getEntryPrice()) <= 0) {
                throw new BadRequestException(
                        "For SELL signal, Stop Loss must be greater than Entry Price.");
            }

            if (request.getTargetPrice().compareTo(request.getEntryPrice()) >= 0) {
                throw new BadRequestException(
                        "For SELL signal, Target Price must be less than Entry Price.");
            }
        }

        // Expiry time validation
        if (!request.getExpiryTime().isAfter(request.getEntryTime())) {
            throw new BadRequestException(
                    "Expiry time must be after entry time.");
        }

        // Entry time validation (not older than 24 hours)
        if (request.getEntryTime().isBefore(LocalDateTime.now().minusHours(24))) {
            throw new BadRequestException(
                    "Entry time cannot be older than 24 hours.");
        }
    }
    private SignalResponse mapToResponse(TradingSignal signal) {

        SignalResponse response = new SignalResponse();

        response.setId(signal.getId());
        response.setSymbol(signal.getSymbol());
        response.setDirection(signal.getDirection());
        response.setEntryPrice(signal.getEntryPrice());
        response.setStopLoss(signal.getStopLoss());
        response.setTargetPrice(signal.getTargetPrice());
        response.setEntryTime(signal.getEntryTime());
        response.setExpiryTime(signal.getExpiryTime());
        response.setCreatedAt(signal.getCreatedAt());
        response.setStatus(signal.getStatus());
        response.setRealizedRoi(signal.getRealizedRoi());

        return response;
    }
    private BigDecimal calculateROI(TradingSignal signal, BigDecimal currentPrice) {

        BigDecimal roi;

        if (signal.getDirection() == Direction.BUY) {

            roi = currentPrice.subtract(signal.getEntryPrice())
                    .divide(signal.getEntryPrice(), 4, java.math.RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));

        } else {

            roi = signal.getEntryPrice().subtract(currentPrice)
                    .divide(signal.getEntryPrice(), 4, java.math.RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }

        return roi.setScale(2, java.math.RoundingMode.HALF_UP);
    }
    @Override
    public List<SignalResponse> getAllSignals() {

        List<TradingSignal> signals = repository.findAll();

        signals.forEach(this::updateSignalStatus);

        return signals.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public SignalResponse getSignalById(Long id) {

        TradingSignal signal = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Signal not found with id: " + id));

        updateSignalStatus(signal);

        return mapToResponse(signal);
    }

    @Override
    public void deleteSignal(Long id) {
        TradingSignal signal = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Signal not found with id: " + id));

        repository.delete(signal);
    }
}

