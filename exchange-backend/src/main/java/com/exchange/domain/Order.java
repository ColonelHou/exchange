package com.exchange.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类
 */
public class Order {

    /**
     * 订单 ID
     */
    private Long id;

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * 用户
     */
    private User user;

    /**
     * 交易对 ID
     */
    private Long tradingPairId;

    /**
     * 交易对
     */
    private TradingPair tradingPair;

    /**
     * 交易对符号（用于MyBatis查询结果映射）
     */
    private String tradingPairSymbol;

    /**
     * 订单类型：LIMIT（限价单），MARKET（市价单）
     */
    private String orderType = "LIMIT";

    /**
     * 买卖方向：BUY（买入），SELL（卖出）
     */
    private String side;

    /**
     * 订单价格（限价单有效）
     */
    private BigDecimal price;

    /**
     * 订单数量
     */
    private BigDecimal amount;

    /**
     * 已成交数量
     */
    private BigDecimal filledAmount = BigDecimal.ZERO;

    /**
     * 订单状态：PENDING（待成交），PARTIAL（部分成交），FILLED（已成交），CANCELLED（已取消）
     */
    private String status = "PENDING";

    /**
     * 手续费率
     */
    private BigDecimal feeRate = new BigDecimal("0.002");

    /**
     * 已成交手续费
     */
    private BigDecimal fee = BigDecimal.ZERO;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    // Constructors
    public Order() {}

    public Order(Long id, User user, TradingPair tradingPair, String orderType, String side,
                 BigDecimal price, BigDecimal amount, BigDecimal filledAmount, String status,
                 BigDecimal feeRate, BigDecimal fee, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.user = user;
        this.tradingPair = tradingPair;
        this.orderType = orderType;
        this.side = side;
        this.price = price;
        this.amount = amount;
        this.filledAmount = filledAmount;
        this.status = status;
        this.feeRate = feeRate;
        this.fee = fee;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public User getUser() {
        return user;
    }

    public Long getTradingPairId() {
        return tradingPairId;
    }

    public TradingPair getTradingPair() {
        return tradingPair;
    }

    public String getTradingPairSymbol() {
        return tradingPairSymbol;
    }

    public void setTradingPairSymbol(String tradingPairSymbol) {
        this.tradingPairSymbol = tradingPairSymbol;
    }

    public String getOrderType() {
        return orderType;
    }

    public String getSide() {
        return side;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getFilledAmount() {
        return filledAmount;
    }

    public String getStatus() {
        return status;
    }

    public BigDecimal getFeeRate() {
        return feeRate;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    // Setters
    public void setId(Long id) {
        this.id = id;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setTradingPairId(Long tradingPairId) {
        this.tradingPairId = tradingPairId;
    }

    public void setTradingPair(TradingPair tradingPair) {
        this.tradingPair = tradingPair;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public void setSide(String side) {
        this.side = side;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setFilledAmount(BigDecimal filledAmount) {
        this.filledAmount = filledAmount;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setFeeRate(BigDecimal feeRate) {
        this.feeRate = feeRate;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Business logic methods
    /**
     * 获取剩余未成交数量
     */
    public BigDecimal getRemainingAmount() {
        return amount.subtract(filledAmount);
    }

    /**
     * 检查订单是否已完全成交
     */
    public boolean isFullyFilled() {
        return filledAmount.compareTo(amount) >= 0;
    }

    /**
     * 检查订单是否已部分成交
     */
    public boolean isPartiallyFilled() {
        return filledAmount.compareTo(BigDecimal.ZERO) > 0 && !isFullyFilled();
    }
}
