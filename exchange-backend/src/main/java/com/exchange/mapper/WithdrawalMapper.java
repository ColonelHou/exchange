package com.exchange.mapper;

import com.exchange.domain.WithdrawalRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * 提现记录 Mapper
 */
@Mapper
public interface WithdrawalMapper {

    /**
     * 通过交易哈希查找
     */
    @Select("SELECT * FROM withdrawal_record WHERE tx_hash = #{txHash}")
    Optional<WithdrawalRecord> findByTxHash(@Param("txHash") String txHash);

    /**
     * 查找用户的提现记录
     */
    @Select("SELECT * FROM withdrawal_record WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<WithdrawalRecord> findByUserId(@Param("userId") Long userId);

    /**
     * 查找用户特定币种的提现记录
     */
    @Select("SELECT * FROM withdrawal_record WHERE user_id = #{userId} AND currency = #{currency} ORDER BY created_at DESC")
    List<WithdrawalRecord> findByUserIdAndCurrency(@Param("userId") Long userId, @Param("currency") String currency);

    /**
     * 查找特定状态的提现记录
     */
    @Select("SELECT * FROM withdrawal_record WHERE status = #{status} ORDER BY created_at DESC")
    List<WithdrawalRecord> findByStatus(@Param("status") String status);
}
