package com.exchange.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成交记录实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Trade {

    /**
     * 成交记录 ID
     */
    private Long id;

    /**
     * 订单（可以关联到主动方的订单）
     */
    private Order order;

    /**
     * Maker 用户（挂单方）
     */
    private User makerUser;

    /**
     * Taker 用户（吃单方）
     */
    private User takerUser;

    /**
     * 交易对
     */
    private TradingPair tradingPair;

    /**
     * 买卖方向（相对于 Taker）：BUY，SELL
     */
    private String side;

    /**
     * 成交价格
     */
    private BigDecimal price;

    /**
     * 成交数量
     */
    private BigDecimal amount;

    /**
     * 成交手续费（通常从数量中扣除）
     */
    private BigDecimal fee = BigDecimal.ZERO;

    /**
     * 成交时间
     */
    private LocalDateTime createdAt;

    /**
     * 计算成交总价值（数量 * 价格）
     */
    public BigDecimal getTotal() {
        return amount.multiply(price);
    }
}
