package com.exchange.mapper;

import com.exchange.domain.Wallet;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * 钱包 Mapper
 */
@Mapper
public interface WalletMapper {

    /**
     * 通过用户 ID 和币种查找钱包
     */
    @Select("SELECT * FROM wallets WHERE user_id = #{userId} AND currency = #{currency}")
    Wallet findByUserIdAndCurrency(@Param("userId") Long userId, @Param("currency") String currency);

    /**
     * 查找用户的所有钱包
     */
    @Select("SELECT * FROM wallets WHERE user_id = #{userId}")
    List<Wallet> findByUserId(@Param("userId") Long userId);

    /**
     * 检查用户是否已有该币种的钱包
     */
    @Select("SELECT COUNT(*) > 0 FROM wallets WHERE user_id = #{userId} AND currency = #{currency}")
    boolean existsByUserIdAndCurrency(@Param("userId") Long userId, @Param("currency") String currency);

    /**
     * 插入钱包记录
     */
    @Insert("INSERT INTO wallets (user_id, currency, balance, frozen, available, created_at, updated_at) " +
            "VALUES (#{userId}, #{wallet.currency}, #{wallet.balance}, #{wallet.frozen}, #{wallet.available}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "wallet.id")
    int insert(@Param("userId") Long userId, @Param("wallet") Wallet wallet);

    /**
     * 更新钱包余额
     */
    @Update("UPDATE wallets SET balance = #{balance}, frozen = #{frozen}, available = #{available}, updated_at = NOW() " +
            "WHERE user_id = #{userId} AND currency = #{currency}")
    int updateBalance(@Param("userId") Long userId, @Param("currency") String currency,
                      @Param("balance") BigDecimal balance, @Param("frozen") BigDecimal frozen,
                      @Param("available") BigDecimal available);
}
