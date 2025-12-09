package com.exchange.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 杠杆借贷记录
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeverageLoan {

    private Long id;

    /**
     * 用户 ID
     */
    private User user;

    /**
     * 关联的杠杆头寸
     */
    private LeveragePosition position;

    /**
     * 借贷货币（计价货币，如 USDT）
     */
    private String currency;

    /**
     * 借贷金额
     */
    private BigDecimal amount;

    /**
     * 利息率（日利率，如 0.0001 表示 0.01% 日利率）
     */
    private BigDecimal interestRate;

    /**
     * 累计利息
     */
    private BigDecimal accumulatedInterest = BigDecimal.ZERO;

    /**
     * 已归还金额
     */
    private BigDecimal repaidAmount = BigDecimal.ZERO;

    /**
     * 借贷状态: ACTIVE (活跃) REPAID (已归还) LIQUIDATED (已清算)
     */
    private String status = "ACTIVE";

    /**
     * 借贷时间
     */
    private LocalDateTime borrowedAt;

    /**
     * 计划还款时间（无固定期限，可随时还款）
     */
    private LocalDateTime dueAt;

    /**
     * 实际还款时间
     */
    private LocalDateTime repaidAt;

    /**
     * 归还利息
     */
    private BigDecimal repaidInterest = BigDecimal.ZERO;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /**
     * 计算应收利息
     */
    public void calculateInterest(LocalDateTime now) {
        if ("REPAID".equals(status) || "LIQUIDATED".equals(status)) {
            return;
        }

        // 计算经过的时间（天数）
        long daysPassed = java.time.temporal.ChronoUnit.DAYS.between(borrowedAt, now);

        // 计算应收利息
        BigDecimal dailyInterest = amount.multiply(interestRate);
        this.accumulatedInterest = dailyInterest.multiply(new BigDecimal(daysPassed));
    }

    /**
     * 计算应还总额（本金 + 利息）
     */
    public BigDecimal getTotalRepayAmount() {
        return amount.add(accumulatedInterest).subtract(repaidAmount).subtract(repaidInterest);
    }

    /**
     * 还款
     */
    public void repay(BigDecimal amount, BigDecimal interest) {
        this.repaidAmount = repaidAmount.add(amount);
        this.repaidInterest = repaidInterest.add(interest);

        // 检查是否已完全还款
        if (repaidAmount.compareTo(this.amount) >= 0 && repaidInterest.compareTo(accumulatedInterest) >= 0) {
            this.status = "REPAID";
            this.repaidAt = LocalDateTime.now();
        }
    }

    /**
     * 检查是否已完全还款
     */
    public boolean isFullyRepaid() {
        return repaidAmount.compareTo(amount) >= 0 &&
               repaidInterest.compareTo(accumulatedInterest) >= 0;
    }

    /**
     * 获取未还款金额
     */
    public BigDecimal getRemainingAmount() {
        return amount.subtract(repaidAmount);
    }

    /**
     * 获取未还利息
     */
    public BigDecimal getRemainingInterest() {
        return accumulatedInterest.subtract(repaidInterest);
    }
}
