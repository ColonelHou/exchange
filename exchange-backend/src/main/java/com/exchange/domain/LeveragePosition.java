package com.exchange.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 杠杆头寸
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeveragePosition {

    private Long id;

    /**
     * 用户 ID
     */
    private User user;

    /**
     * 交易对 ID
     */
    private TradingPair tradingPair;

    /**
     * 杠杆倍数 (2x, 3x, 5x, 10x)
     */
    private Integer leverage;

    /**
     * 方向: LONG (做多) 或 SHORT (做空)
     */
    private String side;

    /**
     * 开仓价格
     */
    private BigDecimal openPrice;

    /**
     * 当前价格
     */
    private BigDecimal currentPrice;

    /**
     * 头寸数量（基础货币）
     */
    private BigDecimal amount;

    /**
     * 借贷金额（计价货币）
     */
    private BigDecimal loanAmount;

    /**
     * 累计利息
     */
    private BigDecimal interest = BigDecimal.ZERO;

    /**
     * 头寸状态: OPEN (开仓) CLOSING (平仓中) CLOSED (已平仓) LIQUIDATING (清算中) LIQUIDATED (已清算)
     */
    private String status = "OPEN";

    /**
     * 保证金率（当前）
     */
    private BigDecimal marginRate;

    /**
     * 初始保证金
     */
    private BigDecimal initialMargin;

    /**
     * 维持保证金率（清算线）
     */
    private BigDecimal maintenanceMarginRate = new BigDecimal("0.05"); // 5%

    /**
     * 开仓时间
     */
    private LocalDateTime openedAt;

    /**
     * 平仓时间
     */
    private LocalDateTime closedAt;

    /**
     * 清算价格（如果被清算）
     */
    private BigDecimal liquidationPrice;

    /**
     * 清算时间
     */
    private LocalDateTime liquidatedAt;

    /**
     * 盈利/亏损
     */
    private BigDecimal pnl = BigDecimal.ZERO;

    /**
     * 盈利率 (%)
     */
    private BigDecimal pnlRate = BigDecimal.ZERO;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /**
     * 计算清算价格
     * LONG: 清算价格 = 开仓价格 * (1 - 1/(杠杆 - 维持保证金率 * 杠杆))
     * SHORT: 清算价格 = 开仓价格 * (1 + 1/(杠杆 - 维持保证金率 * 杠杆))
     */
    public BigDecimal calculateLiquidationPrice() {
        BigDecimal leverageBD = new BigDecimal(leverage);
        BigDecimal divisor = leverageBD.subtract(maintenanceMarginRate.multiply(leverageBD));

        if (divisor.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal ratio = BigDecimal.ONE.divide(divisor, 8, java.math.RoundingMode.HALF_UP);

        if ("LONG".equals(side)) {
            return openPrice.multiply(BigDecimal.ONE.subtract(ratio));
        } else {
            return openPrice.multiply(BigDecimal.ONE.add(ratio));
        }
    }

    /**
     * 计算当前盈亏
     */
    public void updatePnL(BigDecimal price) {
        this.currentPrice = price;

        BigDecimal priceDiff;
        if ("LONG".equals(side)) {
            priceDiff = price.subtract(openPrice);
        } else {
            priceDiff = openPrice.subtract(price);
        }

        this.pnl = amount.multiply(priceDiff).subtract(interest);

        BigDecimal totalValue = amount.multiply(openPrice);
        if (totalValue.compareTo(BigDecimal.ZERO) > 0) {
            this.pnlRate = pnl.divide(totalValue, 4, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal(100));
        }
    }

    /**
     * 计算当前保证金率
     */
    public void updateMarginRate() {
        if (currentPrice == null) {
            return;
        }

        // 头寸价值 = amount * currentPrice
        BigDecimal positionValue = amount.multiply(currentPrice);

        // 权益 = 头寸价值 - 借贷金额 + 盈利 - 利息
        BigDecimal equity = positionValue.subtract(loanAmount).add(pnl);

        // 保证金率 = 权益 / 借贷金额
        if (loanAmount.compareTo(BigDecimal.ZERO) > 0) {
            this.marginRate = equity.divide(loanAmount, 4, java.math.RoundingMode.HALF_UP);
        }
    }

    /**
     * 检查是否应该清算
     */
    public boolean shouldLiquidate() {
        if (marginRate == null) {
            return false;
        }
        return marginRate.compareTo(maintenanceMarginRate) < 0;
    }

    /**
     * 计算借贷利息（按小时计算）
     */
    public void accumulateInterest(BigDecimal hourlyRate) {
        if (closedAt != null || "CLOSED".equals(status)) {
            return;
        }
        BigDecimal hourlyInterest = loanAmount.multiply(hourlyRate);
        this.interest = interest.add(hourlyInterest);
    }
}
