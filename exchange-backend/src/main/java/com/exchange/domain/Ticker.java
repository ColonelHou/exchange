package com.exchange.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 行情数据 (Ticker)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Ticker {

    private Long id;

    private TradingPair tradingPair;

    /**
     * 最新成交价
     */
    private BigDecimal lastPrice;

    /**
     * 买一价
     */
    private BigDecimal bidPrice;

    /**
     * 买一量
     */
    private BigDecimal bidAmount;

    /**
     * 卖一价
     */
    private BigDecimal askPrice;

    /**
     * 卖一量
     */
    private BigDecimal askAmount;

    /**
     * 24小时最高价
     */
    private BigDecimal high24h;

    /**
     * 24小时最低价
     */
    private BigDecimal low24h;

    /**
     * 24小时成交量
     */
    private BigDecimal volume24h;

    /**
     * 24小时涨跌幅 (%)
     */
    private BigDecimal change24h;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 计算买卖价差
     */
    public BigDecimal getSpread() {
        if (askPrice == null || bidPrice == null) {
            return BigDecimal.ZERO;
        }
        return askPrice.subtract(bidPrice);
    }

    /**
     * 计算中间价
     */
    public BigDecimal getMidPrice() {
        if (askPrice == null || bidPrice == null) {
            return lastPrice;
        }
        return askPrice.add(bidPrice).divide(new BigDecimal(2), 8, java.math.RoundingMode.HALF_UP);
    }
}
