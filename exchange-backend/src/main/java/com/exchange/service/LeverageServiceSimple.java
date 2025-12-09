package com.exchange.service;

import com.exchange.domain.LeveragePosition;
import com.exchange.dto.LeveragePositionDTO;
import com.exchange.mapper.LeveragePositionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 简化的杠杆交易服务
 */
@Service("leverageService")
@Slf4j
@RequiredArgsConstructor
public class LeverageServiceSimple {

    private final LeveragePositionMapper leveragePositionMapper;

    /**
     * 获取用户开仓头寸列表
     */
    public List<LeveragePositionDTO> getOpenPositions(Long userId) {
        log.info("获取用户 {} 的开仓头寸列表", userId);
        try {
            List<LeveragePosition> positions = leveragePositionMapper.findOpenPositions(userId);
            return positions.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取开仓头寸列表失败: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * 开仓
     */
    public LeveragePosition openPosition(Long userId, Long tradingPairId, Integer leverage, String side,
                                        BigDecimal margin, BigDecimal openPrice) {
        log.info("用户 {} 开仓: 交易对={}, 杠杆={}, 方向={}, 保证金={}", userId, tradingPairId, leverage, side, margin);

        try {
            // 计算头寸数量和借贷金额
            BigDecimal amount = margin.multiply(new BigDecimal(leverage)).divide(openPrice, 8, java.math.RoundingMode.HALF_UP);
            BigDecimal loanAmount = amount.multiply(new BigDecimal(leverage - 1)).multiply(openPrice);

            LeveragePosition position = new LeveragePosition();
            // 只设置user_id和trading_pair_id为对象ID（数据库会只保存ID）
            position.setLeverage(leverage);
            position.setSide(side);
            position.setOpenPrice(openPrice);
            position.setCurrentPrice(openPrice);
            position.setAmount(amount);
            position.setLoanAmount(loanAmount);
            position.setInterest(BigDecimal.ZERO);
            position.setStatus("OPEN");
            position.setInitialMargin(margin);
            position.setMarginRate(BigDecimal.ONE); // 初始保证金率为100%
            position.setMaintenanceMarginRate(new BigDecimal("0.05")); // 5%清算线
            position.setLiquidationPrice(BigDecimal.ZERO);
            position.setPnl(BigDecimal.ZERO);
            position.setPnlRate(BigDecimal.ZERO);
            position.setOpenedAt(LocalDateTime.now());
            position.setCreatedAt(LocalDateTime.now());
            position.setUpdatedAt(LocalDateTime.now());

            // 临时创建User和TradingPair对象用于Mapper
            com.exchange.domain.User user = new com.exchange.domain.User();
            user.setId(userId);
            position.setUser(user);

            com.exchange.domain.TradingPair tradingPair = new com.exchange.domain.TradingPair();
            tradingPair.setId(tradingPairId);
            position.setTradingPair(tradingPair);

            // 计算清算价格
            position.setLiquidationPrice(position.calculateLiquidationPrice());

            leveragePositionMapper.insert(position);
            log.info("开仓成功，头寸ID: {}", position.getId());
            return position;
        } catch (Exception e) {
            log.error("开仓失败: {}", e.getMessage(), e);
            throw new RuntimeException("开仓失败: " + e.getMessage());
        }
    }

    private LeveragePositionDTO convertToDTO(LeveragePosition position) {
        long openedAtMillis = position.getOpenedAt() != null ?
                position.getOpenedAt().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli() : 0;

        return LeveragePositionDTO.builder()
                .id(position.getId())
                .userId(position.getUser() != null ? position.getUser().getId() : null)
                .tradingPairId(position.getTradingPair() != null ? position.getTradingPair().getId() : null)
                .leverage(position.getLeverage())
                .side(position.getSide())
                .openPrice(position.getOpenPrice())
                .currentPrice(position.getCurrentPrice())
                .amount(position.getAmount())
                .loanAmount(position.getLoanAmount())
                .interest(position.getInterest())
                .status(position.getStatus())
                .marginRate(position.getMarginRate())
                .initialMargin(position.getInitialMargin())
                .liquidationPrice(position.getLiquidationPrice())
                .pnl(position.getPnl())
                .pnlRate(position.getPnlRate())
                .openedAt(openedAtMillis)
                .build();
    }

    /**
     * 获取用户头寸列表（分页）
     */
    public Map<String, Object> getPositions(Long userId, int page, int size, String status, String side, String symbol) {
        log.info("获取用户 {} 的头寸列表，page: {}, size: {}, status: {}, side: {}, symbol: {}",
                userId, page, size, status, side, symbol);

        // 暂时返回空分页数据，确保API可以工作
        Map<String, Object> result = new HashMap<>();
        result.put("content", new ArrayList<>());
        result.put("totalElements", 0);
        result.put("totalPages", 0);
        result.put("size", size);
        result.put("number", page);
        result.put("first", true);
        result.put("last", true);

        return result;
    }

    /**
     * 获取风险摘要
     */
    public Map<String, Object> getRiskSummary(Long userId) {
        log.info("获取用户 {} 的风险摘要", userId);

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalPositions", 0);
        summary.put("totalPositionValue", BigDecimal.ZERO);
        summary.put("totalMargin", BigDecimal.ZERO);
        summary.put("totalPnl", BigDecimal.ZERO);
        summary.put("totalBorrow", BigDecimal.ZERO);
        summary.put("criticalPositions", 0);
        summary.put("highRiskPositions", 0);
        summary.put("mediumRiskPositions", 0);
        summary.put("riskScore", 0);
        summary.put("riskLevel", "LOW");

        return summary;
    }

    /**
     * 获取借贷限额
     */
    public Map<String, Object> getBorrowLimit(Long userId) {
        log.info("获取用户 {} 的借贷限额", userId);

        // 暂时返回固定值
        Map<String, Object> result = new HashMap<>();
        result.put("maxBorrow", new BigDecimal("100000"));
        result.put("currentBorrow", BigDecimal.ZERO);
        result.put("availableBorrow", new BigDecimal("100000"));

        return result;
    }
}