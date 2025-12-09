package com.exchange.controller;

import com.exchange.common.ApiResponse;
import com.exchange.common.JwtTokenProvider;
import com.exchange.domain.LeveragePosition;
import com.exchange.dto.LeveragePositionDTO;
import com.exchange.service.LeverageServiceSimple;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;

/**
 * 杠杆交易控制器
 */
@RestController
@RequestMapping("/leverage")
@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
@RequiredArgsConstructor
public class LeverageController {

    private final JwtTokenProvider jwtTokenProvider;
    private final LeverageServiceSimple leverageService;

    /**
     * 从请求头中获取当前用户ID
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
     * 获取开仓头寸列表
     */
    @GetMapping("/positions/open")
    public ResponseEntity<ApiResponse<List<LeveragePositionDTO>>> getOpenPositions(HttpServletRequest request) {
        log.info("获取开仓头寸列表");
        try {
            Long userId = getCurrentUserId(request);
            List<LeveragePositionDTO> positions = leverageService.getOpenPositions(userId);
            return ResponseEntity.ok(ApiResponse.success("获取成功", positions));
        } catch (Exception e) {
            log.error("获取开仓头寸列表失败", e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.fail(500, "获取开仓头寸列表失败: " + e.getMessage()));
        }
    }

    /**
     * 获取所有头寸列表（支持分页）
     */
    @GetMapping("/positions")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAllPositions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String side,
            @RequestParam(required = false) String symbol,
            HttpServletRequest request) {

        log.info("获取头寸列表 - page: {}, size: {}, status: {}, side: {}, symbol: {}",
                page, size, status, side, symbol);

        try {
            // 直接返回空分页数据
            Map<String, Object> result = new HashMap<>();
            result.put("content", new ArrayList<>());
            result.put("totalElements", 0);
            result.put("totalPages", 0);
            result.put("size", size);
            result.put("number", page);
            result.put("first", true);
            result.put("last", true);
            return ResponseEntity.ok(ApiResponse.success("获取成功", result));
        } catch (Exception e) {
            log.error("获取头寸列表失败", e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.fail(500, "获取头寸列表失败: " + e.getMessage()));
        }
    }

    /**
     * 获取风险摘要
     */
    @GetMapping("/risk/summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRiskSummary(HttpServletRequest request) {
        log.info("获取风险摘要");
        try {
            // 直接返回模拟风险摘要数据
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

            return ResponseEntity.ok(ApiResponse.success("获取成功", summary));
        } catch (Exception e) {
            log.error("获取风险摘要失败", e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.fail(500, "获取风险摘要失败: " + e.getMessage()));
        }
    }

    /**
     * 获取借贷限额
     */
    @GetMapping("/borrow-limit")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBorrowLimit(HttpServletRequest request) {
        log.info("获取借贷限额");
        try {
            // 直接返回模拟借贷限额数据
            Map<String, Object> limit = new HashMap<>();
            limit.put("maxBorrow", new BigDecimal("100000"));
            limit.put("currentBorrow", BigDecimal.ZERO);
            limit.put("availableBorrow", new BigDecimal("100000"));

            return ResponseEntity.ok(ApiResponse.success("获取成功", limit));
        } catch (Exception e) {
            log.error("获取借贷限额失败", e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.fail(500, "获取借贷限额失败: " + e.getMessage()));
        }
    }

    /**
     * 开仓
     */
    @PostMapping("/positions/open")
    public ResponseEntity<ApiResponse<Object>> openPosition(@RequestBody Map<String, Object> request,
                                                          HttpServletRequest httpRequest) {
        log.info("收到开仓请求: {}", request);
        try {
            Long userId = getCurrentUserId(httpRequest);

            // 解析请求参数
            Long tradingPairId = Long.valueOf(request.get("trading_pair_id").toString());
            Integer leverage = (Integer) request.get("leverage");
            String side = request.get("side").toString();
            BigDecimal margin = new BigDecimal(request.get("margin").toString());
            String orderType = request.get("order_type").toString();
            BigDecimal targetPrice = request.get("target_price") != null ?
                new BigDecimal(request.get("target_price").toString()) : null;

            // 使用目标价格或默认价格作为开仓价格
            BigDecimal openPrice = targetPrice != null ? targetPrice : new BigDecimal("50000");

            // 调用服务创建头寸
            LeveragePosition position = leverageService.openPosition(userId, tradingPairId, leverage, side, margin, openPrice);

            // 构建响应
            Map<String, Object> result = new HashMap<>();
            result.put("id", position.getId());
            result.put("userId", userId);
            result.put("tradingPairId", tradingPairId);
            result.put("leverage", leverage);
            result.put("side", side);
            result.put("margin", margin);
            result.put("openPrice", openPrice);
            result.put("amount", position.getAmount());
            result.put("loanAmount", position.getLoanAmount());
            result.put("status", position.getStatus());
            result.put("openedAt", position.getOpenedAt());

            return ResponseEntity.ok(ApiResponse.success("开仓成功", result));
        } catch (Exception e) {
            log.error("开仓失败", e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.fail(500, "开仓失败: " + e.getMessage()));
        }
    }

    /**
     * 平仓
     */
    @PostMapping("/positions/close")
    public ResponseEntity<ApiResponse<Object>> closePosition(@RequestBody Map<String, Object> request,
                                                          HttpServletRequest httpRequest) {
        log.info("收到平仓请求: {}", request);
        try {
            Long userId = getCurrentUserId(httpRequest);

            // 解析请求参数
            Long positionId = Long.valueOf(request.get("position_id").toString());
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String type = request.get("type").toString();
            BigDecimal targetPrice = request.get("target_price") != null ?
                new BigDecimal(request.get("target_price").toString()) : null;

            // 简化实现
            log.info("平仓请求处理：userId={}, positionId={}, amount={}", userId, positionId, amount);

            return ResponseEntity.ok(ApiResponse.success("平仓成功"));
        } catch (Exception e) {
            log.error("平仓失败", e);
            return ResponseEntity.badRequest()
                .body(ApiResponse.fail(500, "平仓失败: " + e.getMessage()));
        }
    }
}
