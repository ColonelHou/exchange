package com.exchange.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 提现记录实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WithdrawalRecord {

    /**
     * 提现 ID
     */
    private Long id;

    /**
     * 用户
     */
    private User user;

    /**
     * 币种
     */
    private String currency;

    /**
     * 提现金额
     */
    private BigDecimal amount;

    /**
     * 提现地址
     */
    private String address;

    /**
     * 手续费
     */
    private BigDecimal fee = BigDecimal.ZERO;

    /**
     * 交易哈希
     */
    private String txHash;

    /**
     * 状态：PENDING, CONFIRMED, FAILED, CANCELLED
     */
    private String status = "PENDING";

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 处理时间
     */
    private LocalDateTime processedAt;
}
