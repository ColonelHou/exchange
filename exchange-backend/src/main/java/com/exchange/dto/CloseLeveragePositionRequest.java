package com.exchange.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 平仓请求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CloseLeveragePositionRequest {

    /**
     * 头寸 ID
     */
    @NotNull(message = "头寸 ID 不能为空")
    @JsonProperty("position_id")
    private Long positionId;

    /**
     * 平仓数量（为空表示全部平仓）
     */
    @DecimalMin(value = "0.00000001", message = "平仓数量必须大于 0")
    private BigDecimal amount;

    /**
     * 平仓价格（可选，用于限价平仓）
     */
    @JsonProperty("target_price")
    private BigDecimal targetPrice;

    /**
     * 订单类型 (MARKET 或 LIMIT)
     */
    private String type = "MARKET";

    /**
     * 是否是强制清算
     */
    @JsonProperty("is_liquidation")
    private Boolean isLiquidation = false;

    /**
     * 保证金
     */
    private BigDecimal margin;
}
