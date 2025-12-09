package com.exchange.service;

import com.exchange.common.Constants;
import com.exchange.common.ExchangeException;
import com.exchange.domain.*;
import com.exchange.mapper.OrderMapper;
import com.exchange.mapper.TradingPairMapper;
import com.exchange.mapper.TradeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 订单服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderMapper orderMapper;
    private final TradingPairMapper tradingPairMapper;
    private final TradeMapper tradeMapper;
    private final WalletService walletService;
    private final MatchingEngine matchingEngine;
    private final UserService userService;
    private final MarketService marketService;

    /**
     * 创建订单
     */
    public Order createOrder(Long userId, Long tradingPairId, String orderType, String side,
                            BigDecimal price, BigDecimal amount) {
        // 验证用户
        User user = userService.findById(userId);

        // 验证交易对
        TradingPair tradingPair = tradingPairMapper.selectById(tradingPairId);
        if (tradingPair == null) {
            throw new ExchangeException(404, "Trading pair not found");
        }

        if (!tradingPair.getIsActive()) {
            throw new ExchangeException(400, "Trading pair is not active");
        }

        // 验证订单类型
        if (!Constants.Order.ORDER_TYPE_LIMIT.equals(orderType) &&
            !Constants.Order.ORDER_TYPE_MARKET.equals(orderType)) {
            throw new ExchangeException(400, "Invalid order type");
        }

        // 验证买卖方向
        if (!Constants.Order.SIDE_BUY.equals(side) &&
            !Constants.Order.SIDE_SELL.equals(side)) {
            throw new ExchangeException(400, "Invalid side");
        }

        // 限价单必须提供价格
        if (Constants.Order.ORDER_TYPE_LIMIT.equals(orderType) && price == null) {
            throw new ExchangeException(400, "Price is required for limit orders");
        }

        // 格式化价格和数量
        if (price != null) {
            price = tradingPair.formatPrice(price);
        }
        amount = tradingPair.formatAmount(amount);

        // 验证订单金额范围
        BigDecimal orderValue = price != null ? amount.multiply(price) : amount;
        if (orderValue.compareTo(tradingPair.getMinOrderAmount()) < 0) {
            throw new ExchangeException(400, "Order amount is below minimum");
        }
        if (orderValue.compareTo(tradingPair.getMaxOrderAmount()) > 0) {
            throw new ExchangeException(400, "Order amount exceeds maximum");
        }

        // 获取手续费率
        UserAccount userAccount = user.getUserAccount();
        BigDecimal feeRate = new BigDecimal("0.002");  // 默认 Taker 费率
        if (userAccount != null) {
            feeRate = userAccount.getTakerFee();
        }

        // 冻结余额
        if (Constants.Order.SIDE_BUY.equals(side)) {
            // 买单：冻结计价币种
            BigDecimal requiredAmount = amount.multiply(price != null ? price : BigDecimal.ONE);
            walletService.freezeBalance(userId, tradingPair.getQuoteCurrency(), requiredAmount);
        } else {
            // 卖单：冻结基础币种
            walletService.freezeBalance(userId, tradingPair.getBaseCurrency(), amount);
        }

        // 创建订单
        Order order = new Order(
            null,  // id will be auto-generated
            user,
            tradingPair,
            orderType,
            side,
            price,
            amount,
            BigDecimal.ZERO,  // filledAmount
            Constants.Order.STATUS_PENDING,  // status
            feeRate,
            BigDecimal.ZERO,  // fee
            LocalDateTime.now(),  // createdAt
            LocalDateTime.now()   // updatedAt
        );

        orderMapper.insert(order);
        log.info("Order created: {} {} {} @ {} by user {}", order.getId(), side,
            amount, price, userId);

        // 执行撮合
        List<Trade> trades = matchingEngine.matchOrder(order);
        if (!trades.isEmpty()) {
            log.info("Order {} matched with {} trades", order.getId(), trades.size());
        }

        Order createdOrder = orderMapper.selectById(order.getId());
        return createdOrder != null ? createdOrder : order;
    }

    /**
     * 取消订单
     */
    public void cancelOrder(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new ExchangeException(404, "Order not found");
        }

        // 验证所有权
        if (!order.getUserId().equals(userId)) {
            throw new ExchangeException(403, "Unauthorized to cancel this order");
        }

        // 只能取消待成交或部分成交的订单
        if (!Constants.Order.STATUS_PENDING.equals(order.getStatus()) &&
            !Constants.Order.STATUS_PARTIAL.equals(order.getStatus())) {
            throw new ExchangeException(400, "Cannot cancel this order");
        }

        // 解冻剩余余额
        BigDecimal remainingAmount = order.getRemainingAmount();
        TradingPair tradingPair = tradingPairMapper.selectById(order.getTradingPairId());
        if (tradingPair == null) {
            throw new ExchangeException(404, "Trading pair not found");
        }

        if (Constants.Order.SIDE_BUY.equals(order.getSide())) {
            // 买单：解冻计价币种
            BigDecimal frozenAmount = remainingAmount.multiply(order.getPrice());
            walletService.unfreezeBalance(userId, tradingPair.getQuoteCurrency(),
                frozenAmount);
        } else {
            // 卖单：解冻基础币种
            walletService.unfreezeBalance(userId, tradingPair.getBaseCurrency(),
                remainingAmount);
        }

        // 更新订单状态
        order.setStatus(Constants.Order.STATUS_CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);

        log.info("Order {} cancelled by user {}", orderId, userId);
    }

    /**
     * 获取用户订单列表
     */
    public Page<Order> getUserOrders(Long userId, Pageable pageable) {
        return orderMapper.selectByUserId(userId, pageable);
    }

    /**
     * 获取用户特定交易对的订单列表
     */
    public Page<Order> getUserOrdersByPair(Long userId, Long tradingPairId, Pageable pageable) {
        return orderMapper.selectByUserIdAndTradingPairId(userId, tradingPairId, pageable);
    }

    /**
     * 获取用户活跃订单
     */
    public List<Order> getUserActiveOrders(Long userId) {
        return orderMapper.selectByUserIdAndStatusIn(userId,
            Arrays.asList(Constants.Order.STATUS_PENDING, Constants.Order.STATUS_PARTIAL));
    }

    /**
     * 获取订单详情
     */
    public Order getOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new ExchangeException(404, "Order not found");
        }
        return order;
    }

    /**
     * 获取订单的成交记录 - DISABLED
     */
    public Page<Trade> getOrderTrades(Long orderId, Pageable pageable) {
        throw new ExchangeException(500, "Not implemented");
    }
}
