package com.exchange.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 订单响应 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private Long id;

    @JsonProperty("trading_pair_id")
    private Long tradingPairId;

    @JsonProperty("trading_pair_symbol")
    private String tradingPairSymbol;

    @JsonProperty("order_type")
    private String orderType;

    private String side;

    private BigDecimal price;

    private BigDecimal amount;

    @JsonProperty("filled_amount")
    private BigDecimal filledAmount;

    @JsonProperty("remaining_amount")
    private BigDecimal remainingAmount;

    private String status;

    @JsonProperty("fee_rate")
    private BigDecimal feeRate;

    private BigDecimal fee;

    @JsonProperty("created_at")
    private Long createdAt;

    @JsonProperty("updated_at")
    private Long updatedAt;

    @JsonProperty("average_price")
    private BigDecimal averagePrice;

    @JsonProperty("total_value")
    private BigDecimal totalValue;

    @JsonProperty("executed_value")
    private BigDecimal executedValue;
}
