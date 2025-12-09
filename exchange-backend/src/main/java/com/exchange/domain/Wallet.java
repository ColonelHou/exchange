package com.exchange.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 钱包实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Wallet {

    /**
     * 钱包 ID
     */
    private Long id;

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * 用户
     */
    private User user;

    /**
     * 币种（BTC、ETH、USDT 等）
     */
    private String currency;

    /**
     * 账户余额（总余额）
     */
    private BigDecimal balance = BigDecimal.ZERO;

    /**
     * 冻结余额（用于挂单、借贷等）
     */
    private BigDecimal frozen = BigDecimal.ZERO;

    /**
     * 可用余额（balance - frozen）
     */
    private BigDecimal available = BigDecimal.ZERO;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 获取可用余额
     */
    public void recalculateAvailable() {
        this.available = this.balance.subtract(this.frozen);
    }
}
