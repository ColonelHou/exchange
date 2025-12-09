package com.exchange.service;

import com.exchange.domain.Trade;
import com.exchange.domain.TradingPair;
import com.exchange.dto.KlineDTO;
import com.exchange.dto.TickerDTO;
import com.exchange.mapper.TradingPairMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 行情服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class MarketService {

    private final TradingPairMapper tradingPairMapper;

    /**
     * 获取最新行情数据
     */
    public TickerDTO getLatestTicker(Long tradingPairId) {
        // 返回模拟数据
        return createMockTicker(tradingPairId);
    }

    /**
     * 获取所有交易对最新行情
     */
    public List<TickerDTO> getAllLatestTickers() {
        // 返回模拟数据
        return createMockTickers();
    }

    /**
     * 获取K线数据
     */
    public List<KlineDTO> getLatestKlines(Long tradingPairId, String interval, Integer limit) {
        // 返回模拟数据
        return createMockKlines(tradingPairId, limit);
    }

    /**
     * 从成交记录更新行情
     */
    public void updateTickerFromTrade(Trade trade) {
        // TODO: 实现更新逻辑
    }

    /**
     * 获取所有交易对
     */
    public List<TradingPair> getAllTradingPairs() {
        return tradingPairMapper.findByIsActiveTrue();
    }

    /**
     * 创建模拟行情数据（用于测试）
     */
    private TickerDTO createMockTicker(Long tradingPairId) {
        TickerDTO dto = new TickerDTO();
        dto.setTradingPairId(tradingPairId);

        double basePrice = 42000;
        if (tradingPairId == 2) basePrice = 2500;
        if (tradingPairId == 3) basePrice = 41000;
        if (tradingPairId == 4) basePrice = 2400;

        dto.setLastPrice(new java.math.BigDecimal(basePrice));
        dto.setBidPrice(new java.math.BigDecimal(basePrice - 10));
        dto.setAskPrice(new java.math.BigDecimal(basePrice + 10));
        dto.setBidAmount(new java.math.BigDecimal("1.5"));
        dto.setAskAmount(new java.math.BigDecimal("1.5"));
        dto.setHigh24h(new java.math.BigDecimal(basePrice * 1.05));
        dto.setLow24h(new java.math.BigDecimal(basePrice * 0.95));
        dto.setVolume24h(new java.math.BigDecimal(1000));
        dto.setChange24h(new java.math.BigDecimal("2.5"));
        dto.setUpdatedAt(System.currentTimeMillis());

        return dto;
    }

    /**
     * 创建模拟所有交易对数据
     */
    private List<TickerDTO> createMockTickers() {
        List<TickerDTO> tickers = new ArrayList<>();
        for (long i = 1; i <= 4; i++) {
            tickers.add(createMockTicker(i));
        }
        return tickers;
    }

    /**
     * 创建模拟K线数据
     */
    private List<KlineDTO> createMockKlines(Long tradingPairId, Integer limit) {
        List<KlineDTO> klines = new ArrayList<>();
        double basePrice = 42000;
        if (tradingPairId == 2) basePrice = 2500;
        if (tradingPairId == 3) basePrice = 41000;
        if (tradingPairId == 4) basePrice = 2400;

        long currentTime = System.currentTimeMillis();
        for (int i = limit - 1; i >= 0; i--) {
            KlineDTO kline = new KlineDTO();
            kline.setTradingPairId(tradingPairId);
            kline.setOpenTime(currentTime - (long) i * 3600000); // 每小时一条

            double variation = (Math.random() - 0.5) * 100;
            double openPrice = basePrice + variation;
            double closePrice = basePrice + variation + (Math.random() - 0.5) * 50;
            double highPrice = Math.max(openPrice, closePrice) + Math.random() * 20;
            double lowPrice = Math.max(Math.min(openPrice, closePrice) - Math.random() * 20, basePrice * 0.9);
            double volume = Math.random() * 1000;

            kline.setOpen(new java.math.BigDecimal(openPrice));
            kline.setClose(new java.math.BigDecimal(closePrice));
            kline.setHigh(new java.math.BigDecimal(highPrice));
            kline.setLow(new java.math.BigDecimal(lowPrice));
            kline.setVolume(new java.math.BigDecimal(volume));
            kline.setQuoteAssetVolume(new java.math.BigDecimal(volume * basePrice));
            kline.setUpdatedAt(System.currentTimeMillis());

            klines.add(kline);
        }

        return klines;
    }
}
