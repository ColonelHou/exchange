package com.exchange.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * K线数据 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KlineDTO {

    @JsonProperty("trading_pair_id")
    private Long tradingPairId;

    private String symbol;

    private String interval;

    @JsonProperty("open_time")
    private Long openTime;

    private BigDecimal open;

    private BigDecimal high;

    private BigDecimal low;

    private BigDecimal close;

    private BigDecimal volume;

    @JsonProperty("quote_asset_volume")
    private BigDecimal quoteAssetVolume;

    @JsonProperty("trade_count")
    private Long tradeCount;

    /**
     * 涨跌幅 (%)
     */
    @JsonProperty("change_percent")
    private BigDecimal changePercent;

    @JsonProperty("updated_at")
    private Long updatedAt;
}
