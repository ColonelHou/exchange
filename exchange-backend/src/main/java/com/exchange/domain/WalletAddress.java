package com.exchange.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 钱包地址实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletAddress {

    /**
     * 地址 ID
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
     * 钱包地址
     */
    private String address;

    /**
     * 是否为活跃地址
     */
    private Boolean isActive = true;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
