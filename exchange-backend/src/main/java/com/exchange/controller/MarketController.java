package com.exchange.controller;

import com.exchange.common.ApiResponse;
import com.exchange.dto.KlineDTO;
import com.exchange.dto.TickerDTO;
import com.exchange.service.MarketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 行情数据控制器
 */
@Slf4j
@RestController
@RequestMapping("/market")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class MarketController {

    private final MarketService marketService;

    /**
     * 获取交易对行情数据
     */
    @GetMapping("/ticker/{tradingPairId}")
    public ResponseEntity<ApiResponse<TickerDTO>> getTicker(@PathVariable Long tradingPairId) {
        TickerDTO ticker = marketService.getLatestTicker(tradingPairId);
        return ResponseEntity.ok(ApiResponse.success("Ticker data retrieved", ticker));
    }

    /**
     * 获取K线数据
     */
    @GetMapping("/klines/{tradingPairId}/latest")
    public ResponseEntity<ApiResponse<List<KlineDTO>>> getKlines(
            @PathVariable Long tradingPairId,
            @RequestParam(defaultValue = "1h") String interval,
            @RequestParam(defaultValue = "100") Integer limit) {
        List<KlineDTO> klines = marketService.getLatestKlines(tradingPairId, interval, limit);
        return ResponseEntity.ok(ApiResponse.success("Kline data retrieved", klines));
    }

    /**
     * 获取行情首页数据（所有交易对的ticker）
     */
    @GetMapping("/tickers")
    public ResponseEntity<ApiResponse<List<TickerDTO>>> getAllTickers() {
        List<TickerDTO> tickers = marketService.getAllLatestTickers();
        return ResponseEntity.ok(ApiResponse.success("All tickers retrieved", tickers));
    }

    /**
     * 获取所有交易对列表
     */
    @GetMapping("/trading-pairs")
    public ResponseEntity<ApiResponse<List<com.exchange.domain.TradingPair>>> getAllTradingPairs() {
        List<com.exchange.domain.TradingPair> tradingPairs = marketService.getAllTradingPairs();
        return ResponseEntity.ok(ApiResponse.success("Trading pairs retrieved", tradingPairs));
    }
}
