package com.exchange.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户资产汇总实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAsset {

    /**
     * 资产 ID
     */
    private Long id;

    /**
     * 关联用户
     */
    private User user;

    /**
     * BTC 总资产
     */
    private BigDecimal totalBtc = BigDecimal.ZERO;

    /**
     * USDT 总资产
     */
    private BigDecimal totalUsdt = BigDecimal.ZERO;

    /**
     * 人民币总资产
     */
    private BigDecimal totalCny = BigDecimal.ZERO;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
