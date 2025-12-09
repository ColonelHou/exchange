package com.exchange.controller;

import com.exchange.common.ApiResponse;
import com.exchange.common.JwtTokenProvider;
import com.exchange.domain.Order;
import com.exchange.domain.Trade;
import com.exchange.dto.CreateOrderRequest;
import com.exchange.dto.OrderDTO;
import com.exchange.dto.OrderResponse;
import com.exchange.dto.TradeDTO;
import com.exchange.service.OrderService;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 订单控制器
 */
@Slf4j
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class OrderController {

    private final OrderService orderService;
    private final JwtTokenProvider jwtTokenProvider;
    private final com.exchange.mapper.TradingPairMapper tradingPairMapper;

    /**
     * 获取当前用户 ID
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            return jwtTokenProvider.getUserIdFromToken(token);
        }
        throw new com.exchange.common.ExchangeException(401, "Unauthorized");
    }

    /**
     * 创建订单
     */
    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        Order order = orderService.createOrder(
            userId,
            request.getTradingPairId(),
            request.getOrderType(),
            request.getSide(),
            request.getPrice(),
            request.getAmount()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Order created successfully", convertToResponse(order)));
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrder(
            @PathVariable Long orderId,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        Order order = orderService.getOrder(orderId);
        // 验证所有权
        if (!order.getUserId().equals(userId)) {
            throw new com.exchange.common.ExchangeException(403, "Unauthorized");
        }

        // 手动获取交易对符号
        if (order.getTradingPairId() != null) {
            com.exchange.domain.TradingPair tradingPair = tradingPairMapper.selectById(order.getTradingPairId());
            if (tradingPair != null) {
                order.setTradingPairSymbol(tradingPair.getSymbol());
            }
        }

        return ResponseEntity.ok(ApiResponse.success("Order details", convertToResponse(order)));
    }

    /**
     * 获取用户订单列表 - 分页
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getUserOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long tradingPairId,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);

        // 创建分页和排序请求
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Order> orders;
        if (tradingPairId != null) {
            orders = orderService.getUserOrdersByPair(userId, tradingPairId, pageable);
        } else {
            orders = orderService.getUserOrders(userId, pageable);
        }

        Page<OrderResponse> responses = orders.map(this::convertToResponse);
        return ResponseEntity.ok(ApiResponse.success("Orders retrieved", responses));
    }

    /**
     * 获取用户活跃订单
     */
    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getActiveOrders(
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        List<Order> orders = orderService.getUserActiveOrders(userId);
        List<OrderResponse> responses = orders.stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Active orders", responses));
    }

    /**
     * 获取订单统计信息
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getOrderStats(
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);

        // 获取所有订单
        Pageable pageable = PageRequest.of(0, Integer.MAX_VALUE);
        Page<Order> allOrders = orderService.getUserOrders(userId, pageable);

        Map<String, Object> stats = new HashMap<>();
        stats.put("total_orders", allOrders.getTotalElements());
        stats.put("active_orders", orderService.getUserActiveOrders(userId).size());

        long completedCount = allOrders.getContent().stream()
            .filter(o -> "FILLED".equals(o.getStatus()))
            .count();
        stats.put("completed_orders", completedCount);

        long cancelledCount = allOrders.getContent().stream()
            .filter(o -> "CANCELLED".equals(o.getStatus()))
            .count();
        stats.put("cancelled_orders", cancelledCount);

        return ResponseEntity.ok(ApiResponse.success("Order statistics", stats));
    }

    /**
     * 取消订单
     */
    @DeleteMapping("/{orderId}")
    public ResponseEntity<ApiResponse<String>> cancelOrder(
            @PathVariable Long orderId,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        orderService.cancelOrder(orderId, userId);
        return ResponseEntity.ok(ApiResponse.success("Order cancelled successfully"));
    }

    /**
     * 转换为 OrderResponse DTO
     */
    private OrderResponse convertToResponse(Order order) {
        BigDecimal totalValue = order.getAmount().multiply(order.getPrice() != null ? order.getPrice() : BigDecimal.ONE);
        BigDecimal executedValue = order.getFilledAmount().multiply(order.getPrice() != null ? order.getPrice() : BigDecimal.ONE);

        BigDecimal averagePrice = BigDecimal.ZERO;
        if (order.getFilledAmount().compareTo(BigDecimal.ZERO) > 0) {
            averagePrice = executedValue.divide(order.getFilledAmount(), 8, java.math.RoundingMode.HALF_UP);
        }

        // Handle null trading pair
        Long tradingPairId = order.getTradingPairId();
        String tradingPairSymbol = order.getTradingPairSymbol();

        return OrderResponse.builder()
            .id(order.getId())
            .tradingPairId(tradingPairId)
            .tradingPairSymbol(tradingPairSymbol)
            .orderType(order.getOrderType())
            .side(order.getSide())
            .price(order.getPrice())
            .amount(order.getAmount())
            .filledAmount(order.getFilledAmount())
            .remainingAmount(order.getRemainingAmount())
            .status(order.getStatus())
            .feeRate(order.getFeeRate())
            .fee(order.getFee())
            .averagePrice(averagePrice)
            .totalValue(totalValue)
            .executedValue(executedValue)
            .createdAt(order.getCreatedAt().atZone(ZoneId.of("UTC")).toInstant().toEpochMilli())
            .updatedAt(order.getUpdatedAt().atZone(ZoneId.of("UTC")).toInstant().toEpochMilli())
            .build();
    }

    /**
     * 转换 Trade 为 DTO
     */
    private TradeDTO convertTradeToDTO(Trade trade) {
        return TradeDTO.builder()
            .id(trade.getId())
            .orderId(trade.getOrder() != null ? trade.getOrder().getId() : null)
            .tradingPairId(trade.getTradingPair().getId())
            .symbol(trade.getTradingPair().getSymbol())
            .side(trade.getSide())
            .price(trade.getPrice())
            .amount(trade.getAmount())
            .fee(trade.getFee())
            .makerUserId(trade.getMakerUser().getId())
            .takerUserId(trade.getTakerUser().getId())
            .createdAt(trade.getCreatedAt().atZone(ZoneId.of("UTC")).toInstant().toEpochMilli())
            .build();
    }
}
