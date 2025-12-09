package com.exchange.mapper;

import com.exchange.domain.KlineData;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * K线数据 Mapper
 */
@Mapper
public interface KlineDataMapper {

    /**
     * 获取指定交易对和周期的K线数据
     */
    @Select("SELECT k.* FROM kline_data k " +
            "JOIN trading_pair tp ON k.trading_pair_id = tp.id " +
            "WHERE tp.id = #{tradingPairId} AND k.interval = #{interval} " +
            "ORDER BY k.open_time DESC")
    List<KlineData> findByTradingPairAndInterval(@Param("tradingPairId") Long tradingPairId,
                                                   @Param("interval") String interval);

    /**
     * 获取最新的K线数据
     */
    @Select("SELECT k.* FROM kline_data k " +
            "JOIN trading_pair tp ON k.trading_pair_id = tp.id " +
            "WHERE tp.id = #{tradingPairId} AND k.interval = #{interval} " +
            "ORDER BY k.open_time DESC LIMIT 1")
    Optional<KlineData> findLatestKline(@Param("tradingPairId") Long tradingPairId,
                                        @Param("interval") String interval);

    /**
     * 获取时间范围内的K线数据
     */
    @Select("SELECT k.* FROM kline_data k " +
            "JOIN trading_pair tp ON k.trading_pair_id = tp.id " +
            "WHERE tp.id = #{tradingPairId} AND k.interval = #{interval} " +
            "AND k.open_time >= #{startTime} AND k.open_time <= #{endTime} " +
            "ORDER BY k.open_time ASC")
    List<KlineData> findByTimeRange(@Param("tradingPairId") Long tradingPairId,
                                     @Param("interval") String interval,
                                     @Param("startTime") LocalDateTime startTime,
                                     @Param("endTime") LocalDateTime endTime);

    /**
     * 检查K线是否存在
     */
    @Select("SELECT COUNT(k.id) > 0 FROM kline_data k " +
            "JOIN trading_pair tp ON k.trading_pair_id = tp.id " +
            "WHERE tp.id = #{tradingPairId} AND k.interval = #{interval} AND k.open_time = #{openTime}")
    boolean existsByPairIntervalAndTime(@Param("tradingPairId") Long tradingPairId,
                                        @Param("interval") String interval,
                                        @Param("openTime") LocalDateTime openTime);

    /**
     * 获取指定数量的最新K线
     */
    @Select("SELECT * FROM kline_data WHERE trading_pair_id = #{tradingPairId} AND interval = #{interval} " +
            "ORDER BY open_time DESC LIMIT #{limit}")
    List<KlineData> findLatestKlines(@Param("tradingPairId") Long tradingPairId,
                                      @Param("interval") String interval,
                                      @Param("limit") int limit);

    /**
     * 获取指定时间的K线
     */
    @Select("SELECT k.* FROM kline_data k " +
            "JOIN trading_pair tp ON k.trading_pair_id = tp.id " +
            "WHERE tp.id = #{tradingPairId} AND k.interval = #{interval} AND k.open_time = #{openTime}")
    Optional<KlineData> findByPairIntervalAndTime(@Param("tradingPairId") Long tradingPairId,
                                                   @Param("interval") String interval,
                                                   @Param("openTime") LocalDateTime openTime);
}
