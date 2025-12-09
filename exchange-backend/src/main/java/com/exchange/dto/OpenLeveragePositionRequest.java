package com.exchange.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import javax.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 开仓请求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OpenLeveragePositionRequest {

    /**
     * 交易对 ID
     */
    @NotNull(message = "交易对 ID 不能为空")
    @JsonProperty("trading_pair_id")
    private Long tradingPairId;

    /**
     * 杠杆倍数 (2, 3, 5, 10)
     */
    @NotNull(message = "杠杆倍数不能为空")
    @Min(value = 2, message = "杠杆倍数至少 2x")
    @Max(value = 10, message = "杠杆倍数最多 10x")
    private Integer leverage;

    /**
     * 方向 (LONG 或 SHORT)
     */
    @NotBlank(message = "方向不能为空")
    @Pattern(regexp = "LONG|SHORT", message = "方向必须是 LONG 或 SHORT")
    private String side;

    /**
     * 投入资金（初始保证金）
     */
    @NotNull(message = "投入资金不能为空")
    @DecimalMin(value = "0.01", message = "投入资金必须大于 0.01")
    private BigDecimal margin;

    /**
     * 目标开仓价格（可选，用于限价开仓）
     */
    @JsonProperty("target_price")
    private BigDecimal targetPrice;

    /**
     * 订单类型 (MARKET 或 LIMIT)
     */
    @NotBlank(message = "订单类型不能为空")
    @Pattern(regexp = "MARKET|LIMIT", message = "订单类型必须是 MARKET 或 LIMIT")
    @JsonProperty("order_type")
    private String orderType = "MARKET";

    /**
     * 止损价格（可选）
     */
    @JsonProperty("stop_loss_price")
    private BigDecimal stopLossPrice;

    /**
     * 止盈价格（可选）
     */
    @JsonProperty("take_profit_price")
    private BigDecimal takeProfitPrice;
}
