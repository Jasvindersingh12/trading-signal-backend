package com.example.tradingsignal.repository;

import com.example.tradingsignal.entity.TradingSignal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TradingSignalRepository extends JpaRepository<TradingSignal, Long> {
}