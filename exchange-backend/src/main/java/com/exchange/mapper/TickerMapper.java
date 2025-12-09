package com.exchange.mapper;

import com.exchange.domain.Ticker;
import com.exchange.domain.TradingPair;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * Ticker 行情 Mapper
 */
@Mapper
public interface TickerMapper {

    /**
     * 获取交易对的行情数据
     */
    @Select("SELECT t.* FROM ticker t " +
            "JOIN trading_pair tp ON t.trading_pair_id = tp.id " +
            "WHERE tp.id = #{tradingPair.id}")
    Optional<Ticker> findByTradingPair(@Param("tradingPair") TradingPair tradingPair);

    /**
     * 获取所有行情数据
     */
    @Select("SELECT * FROM ticker ORDER BY updated_at DESC")
    List<Ticker> findAllTickers();

    /**
     * 获取交易对ID的行情
     */
    @Select("SELECT t.* FROM ticker t WHERE t.trading_pair_id = #{tradingPairId}")
    Optional<Ticker> findByTradingPairId(@Param("tradingPairId") Long tradingPairId);
}
