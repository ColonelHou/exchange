package com.exchange.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户账户实体类
 */
public class UserAccount {

    /**
     * 账户 ID
     */
    private Long id;

    /**
     * 关联用户
     */
    private User user;

    /**
     * 交易手续费等级
     */
    private Integer tradingFeeLevel = 0;

    /**
     * Maker 手续费（挂单费率）
     */
    private BigDecimal makerFee = new BigDecimal("0.0010");

    /**
     * Taker 手续费（吃单费率）
     */
    private BigDecimal takerFee = new BigDecimal("0.0020");

    /**
     * KYC 认证状态：UNVERIFIED, VERIFIED, REJECTED
     */
    private String kycStatus = "UNVERIFIED";

    /**
     * 谷歌认证密钥
     */
    private String googleSecret;

    /**
     * 邮箱验证标志
     */
    private Boolean emailVerified = false;

    /**
     * 手机验证标志
     */
    private Boolean phoneVerified = false;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    // Constructors
    public UserAccount() {}

    public UserAccount(Long id, User user, Integer tradingFeeLevel, BigDecimal makerFee,
                       BigDecimal takerFee, String kycStatus, String googleSecret,
                       Boolean emailVerified, Boolean phoneVerified, LocalDateTime createdAt,
                       LocalDateTime updatedAt) {
        this.id = id;
        this.user = user;
        this.tradingFeeLevel = tradingFeeLevel;
        this.makerFee = makerFee;
        this.takerFee = takerFee;
        this.kycStatus = kycStatus;
        this.googleSecret = googleSecret;
        this.emailVerified = emailVerified;
        this.phoneVerified = phoneVerified;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Integer getTradingFeeLevel() {
        return tradingFeeLevel;
    }

    public BigDecimal getMakerFee() {
        return makerFee;
    }

    public BigDecimal getTakerFee() {
        return takerFee;
    }

    public String getKycStatus() {
        return kycStatus;
    }

    public String getGoogleSecret() {
        return googleSecret;
    }

    public Boolean getEmailVerified() {
        return emailVerified;
    }

    public Boolean getPhoneVerified() {
        return phoneVerified;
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

    public void setUser(User user) {
        this.user = user;
    }

    public void setTradingFeeLevel(Integer tradingFeeLevel) {
        this.tradingFeeLevel = tradingFeeLevel;
    }

    public void setMakerFee(BigDecimal makerFee) {
        this.makerFee = makerFee;
    }

    public void setTakerFee(BigDecimal takerFee) {
        this.takerFee = takerFee;
    }

    public void setKycStatus(String kycStatus) {
        this.kycStatus = kycStatus;
    }

    public void setGoogleSecret(String googleSecret) {
        this.googleSecret = googleSecret;
    }

    public void setEmailVerified(Boolean emailVerified) {
        this.emailVerified = emailVerified;
    }

    public void setPhoneVerified(Boolean phoneVerified) {
        this.phoneVerified = phoneVerified;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
