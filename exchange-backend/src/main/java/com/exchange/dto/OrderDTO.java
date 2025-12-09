package com.exchange.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 订单 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {

    private Long id;

    @JsonProperty("trading_pair_id")
    private Long tradingPairId;

    @JsonProperty("order_type")
    private String orderType;

    private String side;

    private BigDecimal price;

    private BigDecimal amount;

    @JsonProperty("filled_amount")
    private BigDecimal filledAmount;

    private String status;

    @JsonProperty("fee_rate")
    private BigDecimal feeRate;

    private BigDecimal fee;

    @JsonProperty("created_at")
    private Long createdAt;

    @JsonProperty("updated_at")
    private Long updatedAt;
}
