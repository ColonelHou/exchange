package com.exchange.mapper;

import com.exchange.domain.DepositRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * 充值记录 Mapper
 */
@Mapper
public interface DepositMapper {

    /**
     * 通过交易哈希查找
     */
    @Select("SELECT * FROM deposit_record WHERE tx_hash = #{txHash}")
    Optional<DepositRecord> findByTxHash(@Param("txHash") String txHash);

    /**
     * 查找用户的充值记录
     */
    @Select("SELECT * FROM deposit_record WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<DepositRecord> findByUserId(@Param("userId") Long userId);

    /**
     * 查找用户特定币种的充值记录
     */
    @Select("SELECT * FROM deposit_record WHERE user_id = #{userId} AND currency = #{currency} ORDER BY created_at DESC")
    List<DepositRecord> findByUserIdAndCurrency(@Param("userId") Long userId, @Param("currency") String currency);

    /**
     * 查找待确认的充值记录
     */
    @Select("SELECT * FROM deposit_record WHERE status = #{status} ORDER BY created_at DESC")
    List<DepositRecord> findByStatus(@Param("status") String status);
}
