package com.exchange.controller;

import com.exchange.common.ApiResponse;
import com.exchange.common.JwtTokenProvider;
import com.exchange.domain.DepositRecord;
import com.exchange.domain.WithdrawalRecord;
import com.exchange.dto.WalletDTO;
import com.exchange.mapper.DepositRecordMapper;
import com.exchange.mapper.WithdrawalRecordMapper;
import com.exchange.service.WalletService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 钱包控制器
 */
@Slf4j
@RestController
@RequestMapping("/wallet")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class WalletController {

    private final WalletService walletService;
    private final JwtTokenProvider jwtTokenProvider;
    private final DepositRecordMapper depositRecordMapper;
    private final WithdrawalRecordMapper withdrawalRecordMapper;
    private final com.exchange.mapper.WalletMapper walletMapper;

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
     * 获取用户钱包列表
     */
    @GetMapping("/list")
    public ResponseEntity<ApiResponse<List<WalletDTO>>> getUserWallets(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);

        // 确保用户有初始钱包
        walletService.initializeWallets(userId);

        // 从数据库查询真实钱包数据
        List<com.exchange.domain.Wallet> userWallets = walletMapper.findByUserId(userId);

        // 转换为 DTO
        List<WalletDTO> wallets = new ArrayList<>();
        for (com.exchange.domain.Wallet wallet : userWallets) {
            WalletDTO dto = WalletDTO.builder()
                .currency(wallet.getCurrency())
                .balance(wallet.getBalance())
                .frozen(wallet.getFrozen())
                .available(wallet.getAvailable())
                .build();
            wallets.add(dto);
        }

        return ResponseEntity.ok(ApiResponse.success("Wallets retrieved", wallets));
    }

    /**
     * 获取充值历史
     */
    @GetMapping("/deposit-history")
    public ResponseEntity<ApiResponse<Page<DepositRecord>>> getDepositHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);

        // 创建分页和排序请求
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        // 返回模拟数据（空列表）
        Page<DepositRecord> emptyPage = new org.springframework.data.domain.PageImpl<>(
            new ArrayList<>(), pageable, 0);

        return ResponseEntity.ok(ApiResponse.success("Deposit history retrieved", emptyPage));
    }

    /**
     * 获取提现历史
     */
    @GetMapping("/withdrawal-history")
    public ResponseEntity<ApiResponse<Page<WithdrawalRecord>>> getWithdrawalHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);

        // 创建分页和排序请求
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        // 返回模拟数据（空列表）
        Page<WithdrawalRecord> emptyPage = new org.springframework.data.domain.PageImpl<>(
            new ArrayList<>(), pageable, 0);

        return ResponseEntity.ok(ApiResponse.success("Withdrawal history retrieved", emptyPage));
    }

    /**
     * 充值
     */
    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<DepositRecord>> deposit(
            @RequestBody java.util.Map<String, Object> depositRequest,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);

        String currency = (String) depositRequest.get("currency");
        BigDecimal amount = new BigDecimal(depositRequest.get("amount").toString());

        log.info("Processing deposit for user {}: {} {}", userId, amount, currency);

        // 调用钱包服务进行充值
        walletService.processDeposit(userId, currency, amount);

        // 创建充值记录
        DepositRecord record = DepositRecord.builder()
            .currency(currency)
            .amount(amount)
            .status("CONFIRMED")
            .createdAt(java.time.LocalDateTime.now())
            .confirmedAt(java.time.LocalDateTime.now())
            .confirmations(1)
            .build();

        // 保存到数据库
        depositRecordMapper.insertWithUserId(userId, record);

        log.info("Deposit record saved: user={}, currency={}, amount={}", userId, currency, amount);

        return ResponseEntity.ok(ApiResponse.success("Deposit successful", record));
    }

    /**
     * 提现
     */
    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<WithdrawalRecord>> withdraw(
            @RequestBody java.util.Map<String, Object> withdrawalRequest,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);

        String currency = (String) withdrawalRequest.get("currency");
        BigDecimal amount = new BigDecimal(withdrawalRequest.get("amount").toString());
        String address = (String) withdrawalRequest.get("address");

        log.info("Processing withdrawal for user {}: {} {} to {}", userId, amount, currency, address);

        // 调用钱包服务进行提现
        walletService.requestWithdrawal(userId, currency, amount, address);

        // 创建提现记录
        WithdrawalRecord record = WithdrawalRecord.builder()
            .currency(currency)
            .amount(amount)
            .address(address)
            .status("PENDING")
            .createdAt(java.time.LocalDateTime.now())
            .build();

        // 保存到数据库
        withdrawalRecordMapper.insertWithUserId(userId, record);

        log.info("Withdrawal record saved: user={}, currency={}, amount={}, address={}", userId, currency, amount, address);

        return ResponseEntity.ok(ApiResponse.success("Withdrawal submitted", record));
    }

    /**
     * 取消提现
     */
    @PostMapping("/withdrawal/{withdrawalId}/cancel")
    public ResponseEntity<ApiResponse<String>> cancelWithdrawal(
            @PathVariable Long withdrawalId,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);

        // 模拟取消操作
        return ResponseEntity.ok(ApiResponse.success("Withdrawal cancelled successfully"));
    }
}
