package com.exchange.entity;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * 杠杆交易头寸实体类
 */
public class LeveragePosition {
    private Long id;
    private Long userId;
    private Long tradingPairId;
    private String symbol; // Trading pair symbol (from join)
    private Integer leverage;
    private String side; // LONG or SHORT
    private BigDecimal openPrice;
    private BigDecimal currentPrice;
    private BigDecimal amount;
    private BigDecimal loanAmount;
    private BigDecimal interest;
    private BigDecimal initialMargin;
    private BigDecimal maintenanceMarginRate;
    private BigDecimal liquidationPrice;
    private BigDecimal pnl;
    private BigDecimal pnlRate;
    private String status; // OPEN, CLOSING, CLOSED, LIQUIDATING, LIQUIDATED
    private BigDecimal marginRate;
    private Timestamp openedAt;
    private Timestamp closedAt;
    private Timestamp liquidatedAt;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Calculated fields (not in database)
    private BigDecimal positionValue; // Current value of the position
    private BigDecimal equity; // Current equity (margin + PnL - interest)
    private String riskLevel; // LOW, MEDIUM, HIGH, CRITICAL

    // Constructors
    public LeveragePosition() {
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getTradingPairId() {
        return tradingPairId;
    }

    public void setTradingPairId(Long tradingPairId) {
        this.tradingPairId = tradingPairId;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public Integer getLeverage() {
        return leverage;
    }

    public void setLeverage(Integer leverage) {
        this.leverage = leverage;
    }

    public String getSide() {
        return side;
    }

    public void setSide(String side) {
        this.side = side;
    }

    public BigDecimal getOpenPrice() {
        return openPrice;
    }

    public void setOpenPrice(BigDecimal openPrice) {
        this.openPrice = openPrice;
    }

    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(BigDecimal currentPrice) {
        this.currentPrice = currentPrice;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getLoanAmount() {
        return loanAmount;
    }

    public void setLoanAmount(BigDecimal loanAmount) {
        this.loanAmount = loanAmount;
    }

    public BigDecimal getInterest() {
        return interest;
    }

    public void setInterest(BigDecimal interest) {
        this.interest = interest;
    }

    public BigDecimal getInitialMargin() {
        return initialMargin;
    }

    public void setInitialMargin(BigDecimal initialMargin) {
        this.initialMargin = initialMargin;
    }

    public BigDecimal getMaintenanceMarginRate() {
        return maintenanceMarginRate;
    }

    public void setMaintenanceMarginRate(BigDecimal maintenanceMarginRate) {
        this.maintenanceMarginRate = maintenanceMarginRate;
    }

    public BigDecimal getLiquidationPrice() {
        return liquidationPrice;
    }

    public void setLiquidationPrice(BigDecimal liquidationPrice) {
        this.liquidationPrice = liquidationPrice;
    }

    public BigDecimal getPnl() {
        return pnl;
    }

    public void setPnl(BigDecimal pnl) {
        this.pnl = pnl;
    }

    public BigDecimal getPnlRate() {
        return pnlRate;
    }

    public void setPnlRate(BigDecimal pnlRate) {
        this.pnlRate = pnlRate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getMarginRate() {
        return marginRate;
    }

    public void setMarginRate(BigDecimal marginRate) {
        this.marginRate = marginRate;
    }

    public Timestamp getOpenedAt() {
        return openedAt;
    }

    public void setOpenedAt(Timestamp openedAt) {
        this.openedAt = openedAt;
    }

    public Timestamp getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(Timestamp closedAt) {
        this.closedAt = closedAt;
    }

    public Timestamp getLiquidatedAt() {
        return liquidatedAt;
    }

    public void setLiquidatedAt(Timestamp liquidatedAt) {
        this.liquidatedAt = liquidatedAt;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public BigDecimal getPositionValue() {
        return positionValue;
    }

    public void setPositionValue(BigDecimal positionValue) {
        this.positionValue = positionValue;
    }

    public BigDecimal getEquity() {
        return equity;
    }

    public void setEquity(BigDecimal equity) {
        this.equity = equity;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    @Override
    public String toString() {
        return "LeveragePosition{" +
                "id=" + id +
                ", userId=" + userId +
                ", tradingPairId=" + tradingPairId +
                ", symbol='" + symbol + '\'' +
                ", leverage=" + leverage +
                ", side='" + side + '\'' +
                ", openPrice=" + openPrice +
                ", currentPrice=" + currentPrice +
                ", amount=" + amount +
                ", status='" + status + '\'' +
                ", pnl=" + pnl +
                '}';
    }
}
