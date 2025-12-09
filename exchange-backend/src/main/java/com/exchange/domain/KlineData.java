package com.exchange.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * K线数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KlineData {

    private Long id;

    private TradingPair tradingPair;

    /**
     * K线周期: 1m, 5m, 15m, 1h, 4h, 1d
     */
    private String interval;

    /**
     * 开始时间
     */
    private LocalDateTime openTime;

    /**
     * 开盘价
     */
    private BigDecimal open;

    /**
     * 最高价
     */
    private BigDecimal high;

    /**
     * 最低价
     */
    private BigDecimal low;

    /**
     * 收盘价
     */
    private BigDecimal close;

    /**
     * 成交量 (基础货币数量)
     */
    private BigDecimal volume;

    /**
     * 报价货币成交额
     */
    private BigDecimal quoteAssetVolume;

    /**
     * 成交笔数
     */
    private Long tradeCount;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 获取收盘价相对开盘价的涨跌幅 (%)
     */
    public BigDecimal getChangePercent() {
        if (open == null || open.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return close.subtract(open)
            .divide(open, 4, java.math.RoundingMode.HALF_UP)
            .multiply(new BigDecimal(100));
    }

    /**
     * 是否是阳线（收盘价 >= 开盘价）
     */
    public boolean isGreen() {
        return close.compareTo(open) >= 0;
    }
}
