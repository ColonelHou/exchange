package com.exchange.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 成交记录 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeDTO {

    private Long id;

    @JsonProperty("order_id")
    private Long orderId;

    @JsonProperty("trading_pair_id")
    private Long tradingPairId;

    private String symbol;

    private String side;

    private BigDecimal price;

    private BigDecimal amount;

    private BigDecimal fee;

    @JsonProperty("maker_user_id")
    private Long makerUserId;

    @JsonProperty("taker_user_id")
    private Long takerUserId;

    @JsonProperty("created_at")
    private Long createdAt;

    /**
     * 计算成交总价值
     */
    public BigDecimal getTotal() {
        return amount.multiply(price);
    }
}
