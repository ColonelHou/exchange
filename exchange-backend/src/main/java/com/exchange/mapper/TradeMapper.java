package com.exchange.mapper;

import com.exchange.domain.Trade;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 成交记录 Mapper
 */
@Mapper
public interface TradeMapper {

    /**
     * 查找用户作为 Maker 的成交记录
     */
    @Select("SELECT * FROM trade WHERE maker_user_id = #{userId} ORDER BY created_at DESC")
    List<Trade> findByMakerUserId(@Param("userId") Long userId);

    /**
     * 查找用户作为 Taker 的成交记录
     */
    @Select("SELECT * FROM trade WHERE taker_user_id = #{userId} ORDER BY created_at DESC")
    List<Trade> findByTakerUserId(@Param("userId") Long userId);

    /**
     * 查找用户的所有成交记录（Maker 或 Taker）
     */
    @Select("SELECT * FROM trade WHERE maker_user_id = #{makerUserId} OR taker_user_id = #{takerUserId} ORDER BY created_at DESC")
    List<Trade> findByMakerUserIdOrTakerUserId(@Param("makerUserId") Long makerUserId, @Param("takerUserId") Long takerUserId);

    /**
     * 查找交易对的成交记录
     */
    @Select("SELECT * FROM trade WHERE trading_pair_id = #{tradingPairId} ORDER BY created_at DESC")
    List<Trade> findByTradingPairId(@Param("tradingPairId") Long tradingPairId);

    /**
     * 查找指定交易对在时间范围内的成交记录
     */
    @Select("SELECT t.* FROM trade t " +
            "JOIN trading_pair tp ON t.trading_pair_id = tp.id " +
            "WHERE tp.id = #{tradingPairId} " +
            "AND t.created_at >= #{startTime} " +
            "AND t.created_at <= #{endTime} " +
            "ORDER BY t.created_at ASC")
    List<Trade> findTradesByPairAndTimeRange(@Param("tradingPairId") Long tradingPairId,
                                             @Param("startTime") LocalDateTime startTime,
                                             @Param("endTime") LocalDateTime endTime);
}
