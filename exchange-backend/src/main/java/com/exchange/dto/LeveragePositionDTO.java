package com.exchange.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 杠杆头寸 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeveragePositionDTO {

    private Long id;

    @JsonProperty("user_id")
    private Long userId;

    @JsonProperty("trading_pair_id")
    private Long tradingPairId;

    private String symbol;

    private Integer leverage;

    private String side;

    @JsonProperty("open_price")
    private BigDecimal openPrice;

    @JsonProperty("current_price")
    private BigDecimal currentPrice;

    private BigDecimal amount;

    @JsonProperty("loan_amount")
    private BigDecimal loanAmount;

    private BigDecimal interest;

    private String status;

    @JsonProperty("margin_rate")
    private BigDecimal marginRate;

    @JsonProperty("initial_margin")
    private BigDecimal initialMargin;

    @JsonProperty("maintenance_margin_rate")
    private BigDecimal maintenanceMarginRate;

    @JsonProperty("liquidation_price")
    private BigDecimal liquidationPrice;

    private BigDecimal pnl;

    @JsonProperty("pnl_rate")
    private BigDecimal pnlRate;

    @JsonProperty("opened_at")
    private Long openedAt;

    @JsonProperty("closed_at")
    private Long closedAt;

    @JsonProperty("liquidated_at")
    private Long liquidatedAt;

    /**
     * 头寸价值（amount * current_price）
     */
    @JsonProperty("position_value")
    private BigDecimal positionValue;

    /**
     * 权益（头寸价值 - 借贷 + 盈利 - 利息）
     */
    private BigDecimal equity;

    /**
     * 可用净资产
     */
    @JsonProperty("available_balance")
    private BigDecimal availableBalance;

    /**
     * 风险标志
     */
    @JsonProperty("risk_level")
    private String riskLevel; // LOW, MEDIUM, HIGH, CRITICAL
}
