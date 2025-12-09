package com.exchange.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值记录实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepositRecord {

    /**
     * 充值 ID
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
     * 充值金额
     */
    private BigDecimal amount;

    /**
     * 交易哈希
     */
    private String txHash;

    /**
     * 状态：PENDING, CONFIRMED, FAILED
     */
    private String status = "PENDING";

    /**
     * 确认数
     */
    private Integer confirmations = 0;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 确认时间
     */
    private LocalDateTime confirmedAt;
}
