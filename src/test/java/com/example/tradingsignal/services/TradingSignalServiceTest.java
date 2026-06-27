package com.example.tradingsignal.service;

import com.example.tradingsignal.client.BinanceClient;
import com.example.tradingsignal.dto.CreateSignalRequest;
import com.example.tradingsignal.dto.SignalResponse;
import com.example.tradingsignal.enums.Direction;
import com.example.tradingsignal.exception.BadRequestException;
import com.example.tradingsignal.exception.ResourceNotFoundException;
import com.example.tradingsignal.repository.TradingSignalRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.example.tradingsignal.entity.TradingSignal;
import com.example.tradingsignal.enums.SignalStatus;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

class TradingSignalServiceTest {

    @Mock
    private TradingSignalRepository repository;

    @Mock
    private BinanceClient binanceClient;

    @InjectMocks
    private TradingSignalServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldThrowExceptionForInvalidBuySignal() {

        CreateSignalRequest request = new CreateSignalRequest();

        request.setSymbol("BTCUSDT");
        request.setDirection(Direction.BUY);
        request.setEntryPrice(new BigDecimal("100"));

        // Invalid: Stop loss is greater than entry price
        request.setStopLoss(new BigDecimal("110"));

        request.setTargetPrice(new BigDecimal("120"));

        request.setEntryTime(LocalDateTime.now());
        request.setExpiryTime(LocalDateTime.now().plusHours(2));

        Assertions.assertThrows(
                BadRequestException.class,
                () -> service.createSignal(request)
        );
    }
    @Test
    void shouldThrowExceptionForInvalidSellSignal() {

        CreateSignalRequest request = new CreateSignalRequest();

        request.setSymbol("BTCUSDT");
        request.setDirection(Direction.SELL);
        request.setEntryPrice(new BigDecimal("100"));

        // Invalid: Stop loss is less than entry price
        request.setStopLoss(new BigDecimal("90"));

        request.setTargetPrice(new BigDecimal("80"));

        request.setEntryTime(LocalDateTime.now());
        request.setExpiryTime(LocalDateTime.now().plusHours(2));

        Assertions.assertThrows(
                BadRequestException.class,
                () -> service.createSignal(request)
        );
    }
    @Test
    void shouldThrowExceptionWhenExpiryBeforeEntry() {

        CreateSignalRequest request = new CreateSignalRequest();

        request.setSymbol("BTCUSDT");
        request.setDirection(Direction.BUY);

        request.setEntryPrice(new BigDecimal("100"));
        request.setStopLoss(new BigDecimal("90"));
        request.setTargetPrice(new BigDecimal("120"));

        request.setEntryTime(LocalDateTime.now());

        // Invalid: expiry before entry
        request.setExpiryTime(LocalDateTime.now().minusHours(1));

        Assertions.assertThrows(
                BadRequestException.class,
                () -> service.createSignal(request)
        );
    }
    @Test
    void shouldCreateValidSignal() {

        CreateSignalRequest request = new CreateSignalRequest();

        request.setSymbol("BTCUSDT");
        request.setDirection(Direction.BUY);
        request.setEntryPrice(new BigDecimal("100"));
        request.setStopLoss(new BigDecimal("90"));
        request.setTargetPrice(new BigDecimal("120"));
        request.setEntryTime(LocalDateTime.now());
        request.setExpiryTime(LocalDateTime.now().plusHours(2));

        TradingSignal savedSignal = new TradingSignal();
        savedSignal.setId(1L);
        savedSignal.setSymbol(request.getSymbol());
        savedSignal.setDirection(request.getDirection());
        savedSignal.setEntryPrice(request.getEntryPrice());
        savedSignal.setStopLoss(request.getStopLoss());
        savedSignal.setTargetPrice(request.getTargetPrice());
        savedSignal.setEntryTime(request.getEntryTime());
        savedSignal.setExpiryTime(request.getExpiryTime());
        savedSignal.setCreatedAt(LocalDateTime.now());
        savedSignal.setStatus(SignalStatus.OPEN);

        Mockito.when(repository.save(Mockito.any(TradingSignal.class)))
                .thenReturn(savedSignal);

        SignalResponse response = service.createSignal(request);

        Assertions.assertNotNull(response);
        Assertions.assertEquals("BTCUSDT", response.getSymbol());
        Assertions.assertEquals(SignalStatus.OPEN, response.getStatus());
    }
    @Test
    void shouldReturnSignalById() {

        TradingSignal signal = new TradingSignal();

        signal.setId(1L);
        signal.setSymbol("BTCUSDT");
        signal.setDirection(Direction.BUY);
        signal.setEntryPrice(new BigDecimal("100"));
        signal.setStopLoss(new BigDecimal("90"));
        signal.setTargetPrice(new BigDecimal("120"));
        signal.setEntryTime(LocalDateTime.now());
        signal.setExpiryTime(LocalDateTime.now().plusHours(2));
        signal.setCreatedAt(LocalDateTime.now());
        signal.setStatus(SignalStatus.OPEN);

        Mockito.when(repository.findById(1L))
                .thenReturn(Optional.of(signal));

        Mockito.when(binanceClient.getCurrentPrice("BTCUSDT"))
                .thenReturn(new BigDecimal("105"));

        SignalResponse response = service.getSignalById(1L);

        Assertions.assertNotNull(response);
        Assertions.assertEquals(1L, response.getId());
        Assertions.assertEquals("BTCUSDT", response.getSymbol());
    }
    @Test
    void shouldThrowExceptionWhenSignalNotFound() {

        Mockito.when(repository.findById(99L))
                .thenReturn(Optional.empty());

        Assertions.assertThrows(
                ResourceNotFoundException.class,
                () -> service.getSignalById(99L)
        );
    }
    @Test
    void shouldDeleteSignal() {

        TradingSignal signal = new TradingSignal();
        signal.setId(1L);

        Mockito.when(repository.findById(1L))
                .thenReturn(Optional.of(signal));

        service.deleteSignal(1L);

        Mockito.verify(repository).delete(signal);
    }
    @Test
    void shouldUpdateStatusToTargetHit() {

        TradingSignal signal = new TradingSignal();

        signal.setId(1L);
        signal.setSymbol("BTCUSDT");
        signal.setDirection(Direction.BUY);
        signal.setEntryPrice(new BigDecimal("100"));
        signal.setStopLoss(new BigDecimal("90"));
        signal.setTargetPrice(new BigDecimal("120"));
        signal.setEntryTime(LocalDateTime.now());
        signal.setExpiryTime(LocalDateTime.now().plusHours(2));
        signal.setStatus(SignalStatus.OPEN);

        Mockito.when(repository.findById(1L))
                .thenReturn(Optional.of(signal));

        Mockito.when(binanceClient.getCurrentPrice("BTCUSDT"))
                .thenReturn(new BigDecimal("125"));

        service.getSignalById(1L);

        Assertions.assertEquals(SignalStatus.TARGET_HIT, signal.getStatus());
    }
    @Test
    void shouldUpdateStatusToStopLossHit() {

        TradingSignal signal = new TradingSignal();

        signal.setId(1L);
        signal.setSymbol("BTCUSDT");
        signal.setDirection(Direction.BUY);
        signal.setEntryPrice(new BigDecimal("100"));
        signal.setStopLoss(new BigDecimal("90"));
        signal.setTargetPrice(new BigDecimal("120"));
        signal.setEntryTime(LocalDateTime.now());
        signal.setExpiryTime(LocalDateTime.now().plusHours(2));
        signal.setStatus(SignalStatus.OPEN);

        Mockito.when(repository.findById(1L))
                .thenReturn(Optional.of(signal));

        Mockito.when(binanceClient.getCurrentPrice("BTCUSDT"))
                .thenReturn(new BigDecimal("85"));

        service.getSignalById(1L);

        Assertions.assertEquals(SignalStatus.STOPLOSS_HIT, signal.getStatus());
    }
    @Test
    void shouldUpdateStatusToExpired() {

        TradingSignal signal = new TradingSignal();

        signal.setId(1L);
        signal.setSymbol("BTCUSDT");
        signal.setDirection(Direction.BUY);
        signal.setEntryPrice(new BigDecimal("100"));
        signal.setStopLoss(new BigDecimal("90"));
        signal.setTargetPrice(new BigDecimal("120"));
        signal.setEntryTime(LocalDateTime.now().minusDays(2));
        signal.setExpiryTime(LocalDateTime.now().minusHours(1));
        signal.setStatus(SignalStatus.OPEN);

        Mockito.when(repository.findById(1L))
                .thenReturn(Optional.of(signal));

        service.getSignalById(1L);

        Assertions.assertEquals(SignalStatus.EXPIRED, signal.getStatus());
    }
    @Test
    void shouldCalculateBuyROI() {

        TradingSignal signal = new TradingSignal();

        signal.setId(1L);
        signal.setSymbol("BTCUSDT");
        signal.setDirection(Direction.BUY);
        signal.setEntryPrice(new BigDecimal("100"));
        signal.setStopLoss(new BigDecimal("90"));
        signal.setTargetPrice(new BigDecimal("120"));
        signal.setEntryTime(LocalDateTime.now());
        signal.setExpiryTime(LocalDateTime.now().plusHours(2));
        signal.setStatus(SignalStatus.OPEN);

        Mockito.when(repository.findById(1L))
                .thenReturn(Optional.of(signal));

        Mockito.when(binanceClient.getCurrentPrice("BTCUSDT"))
                .thenReturn(new BigDecimal("110"));

        SignalResponse response = service.getSignalById(1L);

        Assertions.assertEquals(new BigDecimal("10.00"), response.getRealizedRoi());
    }
    @Test
    void shouldCalculateSellROI() {

        TradingSignal signal = new TradingSignal();

        signal.setId(1L);
        signal.setSymbol("BTCUSDT");
        signal.setDirection(Direction.SELL);
        signal.setEntryPrice(new BigDecimal("100"));
        signal.setStopLoss(new BigDecimal("110"));
        signal.setTargetPrice(new BigDecimal("80"));
        signal.setEntryTime(LocalDateTime.now());
        signal.setExpiryTime(LocalDateTime.now().plusHours(2));
        signal.setStatus(SignalStatus.OPEN);

        Mockito.when(repository.findById(1L))
                .thenReturn(Optional.of(signal));

        Mockito.when(binanceClient.getCurrentPrice("BTCUSDT"))
                .thenReturn(new BigDecimal("90"));

        SignalResponse response = service.getSignalById(1L);

        Assertions.assertEquals(new BigDecimal("10.00"), response.getRealizedRoi());
    }
}