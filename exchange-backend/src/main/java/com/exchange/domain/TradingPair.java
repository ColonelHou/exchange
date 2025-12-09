package com.exchange.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 交易对实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradingPair {

    /**
     * 交易对 ID
     */
    private Long id;

    /**
     * 基础币种（如 BTC）
     */
    private String baseCurrency;

    /**
     * 计价币种（如 USDT）
     */
    private String quoteCurrency;

    /**
     * 交易对符号（如 BTCUSDT）
     */
    private String symbol;

    /**
     * 是否活跃
     */
    private Boolean isActive = true;

    /**
     * 最小订单金额
     */
    private BigDecimal minOrderAmount = new BigDecimal("0.001");

    /**
     * 最大订单金额
     */
    private BigDecimal maxOrderAmount = new BigDecimal("1000000");

    /**
     * 价格精度（小数位数）
     */
    private Integer pricePrecision = 8;

    /**
     * 数量精度（小数位数）
     */
    private Integer amountPrecision = 8;

    /**
     * 最新价格
     */
    private BigDecimal lastPrice;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 格式化价格
     */
    public BigDecimal formatPrice(BigDecimal price) {
        return price.setScale(pricePrecision, java.math.RoundingMode.DOWN);
    }

    /**
     * 格式化数量
     */
    public BigDecimal formatAmount(BigDecimal amount) {
        return amount.setScale(amountPrecision, java.math.RoundingMode.DOWN);
    }
}
