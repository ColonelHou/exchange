package com.exchange.service;

import com.exchange.common.ExchangeException;
import com.exchange.domain.Wallet;
import com.exchange.mapper.WalletMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 钱包服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class WalletService {

    private final WalletMapper walletMapper;

    /**
     * 初始化用户钱包（为常用币种创建钱包）
     */
    public void initializeWallets(Long userId) {
        String[] currencies = {"BTC", "ETH", "USDT", "BNB"};
        for (String currency : currencies) {
            if (!walletMapper.existsByUserIdAndCurrency(userId, currency)) {
                Wallet wallet = Wallet.builder()
                    .currency(currency)
                    .balance(BigDecimal.ZERO)
                    .frozen(BigDecimal.ZERO)
                    .available(BigDecimal.ZERO)
                    .build();
                walletMapper.insert(userId, wallet);
                log.info("Initialized wallet for user {} with currency {}", userId, currency);
            }
        }
    }

    /**
     * 增加余额
     */
    public void addBalance(Long userId, String currency, BigDecimal amount) {
        Wallet wallet = getOrCreateWallet(userId, currency);
        BigDecimal newBalance = wallet.getBalance().add(amount);
        BigDecimal newAvailable = wallet.getAvailable().add(amount);

        walletMapper.updateBalance(userId, currency, newBalance, wallet.getFrozen(), newAvailable);
        log.info("Added {} {} to user {} wallet. New balance: {}", amount, currency, userId, newBalance);
    }

    /**
     * 扣除余额
     */
    public void deductBalance(Long userId, String currency, BigDecimal amount) {
        Wallet wallet = getOrCreateWallet(userId, currency);

        if (wallet.getAvailable().compareTo(amount) < 0) {
            throw new ExchangeException(400, "Insufficient balance");
        }

        BigDecimal newBalance = wallet.getBalance().subtract(amount);
        BigDecimal newAvailable = wallet.getAvailable().subtract(amount);

        walletMapper.updateBalance(userId, currency, newBalance, wallet.getFrozen(), newAvailable);
        log.info("Deducted {} {} from user {} wallet. New balance: {}", amount, currency, userId, newBalance);
    }

    /**
     * 冻结余额
     */
    public void freezeBalance(Long userId, String currency, BigDecimal amount) {
        Wallet wallet = getOrCreateWallet(userId, currency);

        if (wallet.getAvailable().compareTo(amount) < 0) {
            throw new ExchangeException(400, "Insufficient available balance to freeze");
        }

        BigDecimal newFrozen = wallet.getFrozen().add(amount);
        BigDecimal newAvailable = wallet.getAvailable().subtract(amount);

        walletMapper.updateBalance(userId, currency, wallet.getBalance(), newFrozen, newAvailable);
        log.info("Froze {} {} for user {}. New frozen: {}", amount, currency, userId, newFrozen);
    }

    /**
     * 解冻余额
     */
    public void unfreezeBalance(Long userId, String currency, BigDecimal amount) {
        Wallet wallet = getOrCreateWallet(userId, currency);

        if (wallet.getFrozen().compareTo(amount) < 0) {
            throw new ExchangeException(400, "Insufficient frozen balance to unfreeze");
        }

        BigDecimal newFrozen = wallet.getFrozen().subtract(amount);
        BigDecimal newAvailable = wallet.getAvailable().add(amount);

        walletMapper.updateBalance(userId, currency, wallet.getBalance(), newFrozen, newAvailable);
        log.info("Unfroze {} {} for user {}. New frozen: {}", amount, currency, userId, newFrozen);
    }

    /**
     * 获取可用余额
     */
    public BigDecimal getAvailableBalance(Long userId, String currency) {
        Wallet wallet = walletMapper.findByUserIdAndCurrency(userId, currency);
        return wallet != null ? wallet.getAvailable() : BigDecimal.ZERO;
    }

    /**
     * 处理充值
     */
    public void processDeposit(Long userId, String currency, BigDecimal amount) {
        addBalance(userId, currency, amount);
        log.info("Processed deposit for user {}: {} {}", userId, amount, currency);
    }

    /**
     * 请求提现
     */
    public void requestWithdrawal(Long userId, String currency, BigDecimal amount, String address) {
        // 提现时先冻结余额
        freezeBalance(userId, currency, amount);
        log.info("Requested withdrawal for user {}: {} {} to {}", userId, amount, currency, address);
    }

    /**
     * 取消提现
     */
    public void cancelWithdrawal(Long withdrawalId) {
        // NOT IMPLEMENTED
    }

    /**
     * 获取或创建钱包
     */
    private Wallet getOrCreateWallet(Long userId, String currency) {
        Wallet wallet = walletMapper.findByUserIdAndCurrency(userId, currency);

        if (wallet == null) {
            // 如果钱包不存在，创建一个
            wallet = Wallet.builder()
                .currency(currency)
                .balance(BigDecimal.ZERO)
                .frozen(BigDecimal.ZERO)
                .available(BigDecimal.ZERO)
                .build();
            walletMapper.insert(userId, wallet);
            log.info("Created new wallet for user {} with currency {}", userId, currency);

            // 重新查询以获取完整数据
            wallet = walletMapper.findByUserIdAndCurrency(userId, currency);
        }

        return wallet;
    }

    public org.springframework.data.domain.Page<com.exchange.domain.DepositRecord> getDepositHistory(Long userId, org.springframework.data.domain.Pageable pageable) {
        return new org.springframework.data.domain.PageImpl<>(java.util.Collections.emptyList(), pageable, 0);
    }

    public org.springframework.data.domain.Page<com.exchange.domain.WithdrawalRecord> getWithdrawalHistory(Long userId, org.springframework.data.domain.Pageable pageable) {
        return new org.springframework.data.domain.PageImpl<>(java.util.Collections.emptyList(), pageable, 0);
    }
}
