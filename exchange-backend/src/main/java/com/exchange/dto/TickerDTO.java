package com.exchange.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 行情数据 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TickerDTO {

    @JsonProperty("trading_pair_id")
    private Long tradingPairId;

    private String symbol;

    @JsonProperty("last_price")
    private BigDecimal lastPrice;

    @JsonProperty("bid_price")
    private BigDecimal bidPrice;

    @JsonProperty("bid_amount")
    private BigDecimal bidAmount;

    @JsonProperty("ask_price")
    private BigDecimal askPrice;

    @JsonProperty("ask_amount")
    private BigDecimal askAmount;

    @JsonProperty("high_24h")
    private BigDecimal high24h;

    @JsonProperty("low_24h")
    private BigDecimal low24h;

    @JsonProperty("volume_24h")
    private BigDecimal volume24h;

    @JsonProperty("change_24h")
    private BigDecimal change24h;

    @JsonProperty("updated_at")
    private Long updatedAt;
}
