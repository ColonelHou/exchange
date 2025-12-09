package com.exchange.mapper;

import com.exchange.domain.TradingPair;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * 交易对 Mapper
 */
@Mapper
public interface TradingPairMapper {

    /**
     * 通过符号查找交易对
     */
    @Select("SELECT * FROM trading_pairs WHERE symbol = #{symbol}")
    Optional<TradingPair> findBySymbol(@Param("symbol") String symbol);

    /**
     * 通过基础币种和计价币种查找
     */
    @Select("SELECT * FROM trading_pairs WHERE base_currency = #{baseCurrency} AND quote_currency = #{quoteCurrency}")
    Optional<TradingPair> findByBaseCurrencyAndQuoteCurrency(@Param("baseCurrency") String baseCurrency,
                                                              @Param("quoteCurrency") String quoteCurrency);

    /**
     * 获取所有活跃的交易对
     */
    @Select("SELECT * FROM trading_pairs WHERE is_active = true")
    List<TradingPair> findByIsActiveTrue();

    /**
     * 检查交易对是否存在
     */
    @Select("SELECT COUNT(*) > 0 FROM trading_pairs WHERE symbol = #{symbol}")
    boolean existsBySymbol(@Param("symbol") String symbol);

    /**
     * 通过 ID 查找交易对
     */
    @Select("SELECT * FROM trading_pairs WHERE id = #{id}")
    TradingPair selectById(@Param("id") Long id);
}
