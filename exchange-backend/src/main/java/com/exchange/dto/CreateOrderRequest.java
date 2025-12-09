package com.exchange.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 创建订单请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {

    /**
     * 交易对 ID
     */
    @NotNull(message = "Trading pair ID is required")
    private Long tradingPairId;

    /**
     * 订单类型：LIMIT, MARKET
     */
    @NotBlank(message = "Order type is required")
    private String orderType;

    /**
     * 买卖方向：BUY, SELL
     */
    @NotBlank(message = "Side is required")
    private String side;

    /**
     * 价格（限价单必需）
     */
    private BigDecimal price;

    /**
     * 数量
     */
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;
}
