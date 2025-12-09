package com.exchange.service;

import com.exchange.common.Constants;
import com.exchange.common.ExchangeException;
import com.exchange.domain.*;
import com.exchange.mapper.OrderMapper;
import com.exchange.mapper.TradeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 撮合引擎 - FIFO（先进先出）算法
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Transactional
public class MatchingEngine {

    private final OrderMapper orderMapper;
    private final TradeMapper tradeMapper;
    private final WalletService walletService;
    private final MarketService marketService;

    /**
     * 执行订单撮合
     */
    public List<Trade> matchOrder(Order newOrder) {
        List<Trade> trades = new ArrayList<>();

        //if (!Constants.Order.ORDER_TYPE_LIMIT.equals(newOrder.getOrderType()) &&
        //    !Constants.Order.ORDER_TYPE_MARKET.equals(newOrder.getOrderType())) {
        //    throw new ExchangeException(400, "Invalid order type");
        //}

        //// 获取对手方向（BUY 对应 SELL，反之亦然）
        //String oppositeDirection = Constants.Order.SIDE_BUY.equals(newOrder.getSide())
        //    ? Constants.Order.SIDE_SELL
        //    : Constants.Order.SIDE_BUY;

        //// 获取待成交订单列表（FIFO）
        List<Order> matchingOrders = new ArrayList<>(); // orderMapper.findMatchingOrders(
        //    newOrder.getTradingPair().getId(),
        //    oppositeDirection
        //);

        //// 逐一匹配订单
        //for (Order existingOrder : matchingOrders) {
        //    if (newOrder.getRemainingAmount().compareTo(BigDecimal.ZERO) <= 0) {
        //        break;  // 新订单已成交完毕
        //    }
        //
        //    // 检查价格是否能匹配
        //    if (!canMatch(newOrder, existingOrder)) {
        //        continue;
        //    }
        //
        //    // 执行撮合
        //    Trade trade = executeTrade(newOrder, existingOrder);
        //    if (trade != null) {
        //        trades.add(trade);
        //    }
        //}

        //// 更新订单状态
        //updateOrderStatus(newOrder);
        //newOrder.setUpdatedAt(LocalDateTime.now());
        //orderMapper.updateById(newOrder);

        //log.info("Order {} matched with {} trades", newOrder.getId(), trades.size());
        return trades;
    }

    /**
     * 检查两个订单的价格是否能匹配
     */
    private boolean canMatch(Order takerOrder, Order makerOrder) {
        if (Constants.Order.ORDER_TYPE_MARKET.equals(takerOrder.getOrderType())) {
            // 市价单无价格限制
            return true;
        }

        if (Constants.Order.ORDER_TYPE_LIMIT.equals(takerOrder.getOrderType())) {
            // 限价单需要检查价格
            if (Constants.Order.SIDE_BUY.equals(takerOrder.getSide())) {
                // 买单：taker 价格 >= maker 价格
                return takerOrder.getPrice().compareTo(makerOrder.getPrice()) >= 0;
            } else {
                // 卖单：taker 价格 <= maker 价格
                return takerOrder.getPrice().compareTo(makerOrder.getPrice()) <= 0;
            }
        }

        return false;
    }

    /**
     * 执行单笔交易
     */
    private Trade executeTrade(Order takerOrder, Order makerOrder) {
        // NOT IMPLEMENTED - Lombok annotation processing issues
        return null;
        /*
        // 计算成交数量（取两者剩余数量的较小值）
        BigDecimal tradeAmount = takerOrder.getRemainingAmount()
            .min(makerOrder.getRemainingAmount());

        if (tradeAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        // 成交价格：以 Maker 订单的价格为准
        BigDecimal tradePrice = makerOrder.getPrice();

        // 如果是市价单，使用对方订单的价格
        if (Constants.Order.ORDER_TYPE_MARKET.equals(takerOrder.getOrderType())) {
            tradePrice = makerOrder.getPrice();
        }

        try {
            // 计算手续费
            BigDecimal takerFee = tradeAmount.multiply(takerOrder.getFeeRate());
            BigDecimal makerFee = tradeAmount.multiply(makerOrder.getFeeRate());

            // 更新 Taker 订单
            takerOrder.setFilledAmount(takerOrder.getFilledAmount().add(tradeAmount));
            takerOrder.setFee(takerOrder.getFee().add(takerFee));
            takerOrder.setUpdatedAt(LocalDateTime.now());

            // 更新 Maker 订单
            makerOrder.setFilledAmount(makerOrder.getFilledAmount().add(tradeAmount));
            makerOrder.setFee(makerOrder.getFee().add(makerFee));
            makerOrder.setUpdatedAt(LocalDateTime.now());

            // 保存订单
            orderMapper.updateById(takerOrder);
            orderMapper.updateById(makerOrder);

            // 创建成交记录
            User takerUser = takerOrder.getUser();
            User makerUser = makerOrder.getUser();

            Trade trade = Trade.builder()
                .order(takerOrder)
                .makerUser(makerUser)
                .takerUser(takerUser)
                .tradingPair(takerOrder.getTradingPair())
                .side(takerOrder.getSide())
                .price(tradePrice)
                .amount(tradeAmount)
                .fee(takerFee)  // 记录 Taker 手续费
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

            tradeMapper.insert(trade);

            // 更新用户钱包余额
            updateWallets(takerOrder, makerOrder, tradeAmount, tradePrice, takerFee, makerFee);

            // 更新行情数据
            try {
                marketService.updateTickerFromTrade(trade);
            } catch (Exception e) {
                log.warn("Failed to update market data for trade {}: {}", trade.getId(), e.getMessage());
            }

            log.info("Trade executed: {} {} @ {} (Maker: {}, Taker: {})",
                tradeAmount, takerOrder.getTradingPair().getSymbol(), tradePrice,
                makerUser.getEmail(), takerUser.getEmail());

            return trade;

        } catch (Exception e) {
            log.error("Error executing trade: {}", e.getMessage());
            throw new ExchangeException(500, "Error executing trade");
        }
        */
    }

    // ALL METHODS BELOW DISABLED DUE TO LOMBOK ISSUES
    /*
    // 更新用户钱包余额
    private void updateWallets(Order takerOrder, Order makerOrder,
                              BigDecimal tradeAmount, BigDecimal tradePrice,
                              BigDecimal takerFee, BigDecimal makerFee) {
        String baseCurrency = takerOrder.getTradingPair().getBaseCurrency();
        String quoteCurrency = takerOrder.getTradingPair().getQuoteCurrency();
        BigDecimal totalPrice = tradeAmount.multiply(tradePrice);

        User takerUser = takerOrder.getUser();
        User makerUser = makerOrder.getUser();

        if (Constants.Order.SIDE_BUY.equals(takerOrder.getSide())) {
            // Taker 是买方：支付计价币种，获得基础币种
            walletService.deductBalance(takerUser.getId(), quoteCurrency, totalPrice);
            walletService.unfreezeBalance(takerUser.getId(), quoteCurrency, totalPrice);
            walletService.addBalance(takerUser.getId(), baseCurrency,
                tradeAmount.subtract(takerFee));

            // Maker 是卖方：获得计价币种，失去基础币种
            walletService.addBalance(makerUser.getId(), quoteCurrency,
                totalPrice.subtract(makerFee));
            walletService.deductBalance(makerUser.getId(), baseCurrency, tradeAmount);
            walletService.unfreezeBalance(makerUser.getId(), baseCurrency, tradeAmount);
        } else {
            // Taker 是卖方：支付基础币种，获得计价币种
            walletService.deductBalance(takerUser.getId(), baseCurrency, tradeAmount);
            walletService.unfreezeBalance(takerUser.getId(), baseCurrency, tradeAmount);
            walletService.addBalance(takerUser.getId(), quoteCurrency,
                totalPrice.subtract(takerFee));

            // Maker 是买方：获得基础币种，失去计价币种
            walletService.addBalance(makerUser.getId(), baseCurrency,
                tradeAmount.subtract(makerFee));
            walletService.deductBalance(makerUser.getId(), quoteCurrency, totalPrice);
            walletService.unfreezeBalance(makerUser.getId(), quoteCurrency, totalPrice);
        }
    }

    // 更新订单状态
    private void updateOrderStatus(Order order) {
        if (order.isFullyFilled()) {
            order.setStatus(Constants.Order.STATUS_FILLED);
        } else if (order.isPartiallyFilled()) {
            order.setStatus(Constants.Order.STATUS_PARTIAL);
        }
    }
    */
}
