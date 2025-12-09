package com.exchange.mapper;

import com.exchange.domain.Order;
import org.apache.ibatis.annotations.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 订单 Mapper
 */
@Mapper
public interface OrderMapper {

    /**
     * Default method implementations for pagination
     */
    default Page<Order> selectByUserId(Long userId, Pageable pageable) {
        int offset = (int) pageable.getOffset();
        int limit = pageable.getPageSize();
        List<Order> content = selectByUserIdWithPagination(userId, offset, limit);
        long total = countByUserId(userId);
        return new PageImpl<>(content, pageable, total);
    }

    default Page<Order> selectByUserIdAndTradingPairId(Long userId, Long tradingPairId, Pageable pageable) {
        int offset = (int) pageable.getOffset();
        int limit = pageable.getPageSize();
        List<Order> content = selectByUserIdAndTradingPairIdWithPagination(userId, tradingPairId, offset, limit);
        long total = countByUserId(userId); // Could be optimized with a more specific count
        return new PageImpl<>(content, pageable, total);
    }

    /**
     * 通过订单 ID 查找订单
     */
    @Select("SELECT o.*, tp.symbol as trading_pair_symbol FROM orders o LEFT JOIN trading_pairs tp ON o.trading_pair_id = tp.id WHERE o.id = #{id}")
    Order selectById(@Param("id") Long id);

    /**
     * 通过用户 ID 查找订单
     */
    @Select("SELECT o.*, tp.symbol as trading_pair_symbol FROM orders o LEFT JOIN trading_pairs tp ON o.trading_pair_id = tp.id WHERE o.user_id = #{userId} ORDER BY o.created_at DESC")
    List<Order> findByUserId(@Param("userId") Long userId);

    /**
     * 通过用户 ID 分页查找订单
     */
    @Select("SELECT o.*, tp.symbol as trading_pair_symbol FROM orders o LEFT JOIN trading_pairs tp ON o.trading_pair_id = tp.id WHERE o.user_id = #{userId} ORDER BY o.created_at DESC LIMIT #{offset}, #{limit}")
    List<Order> selectByUserIdWithPagination(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);

    /**
     * 通过用户 ID 查询订单总数
     */
    @Select("SELECT COUNT(*) FROM orders WHERE user_id = #{userId}")
    long countByUserId(@Param("userId") Long userId);

    /**
     * 通过用户 ID 和交易对分页查找订单
     */
    @Select("SELECT o.*, tp.symbol as trading_pair_symbol FROM orders o LEFT JOIN trading_pairs tp ON o.trading_pair_id = tp.id WHERE o.user_id = #{userId} AND o.trading_pair_id = #{tradingPairId} ORDER BY o.created_at DESC LIMIT #{offset}, #{limit}")
    List<Order> selectByUserIdAndTradingPairIdWithPagination(@Param("userId") Long userId, @Param("tradingPairId") Long tradingPairId, @Param("offset") int offset, @Param("limit") int limit);

    /**
     * 通过用户 ID 和状态分页查找订单
     */
    @Select("<script>" +
            "SELECT o.*, tp.symbol as trading_pair_symbol FROM orders o LEFT JOIN trading_pairs tp ON o.trading_pair_id = tp.id WHERE o.user_id = #{userId} AND o.status IN " +
            "<foreach item='status' collection='statuses' open='(' separator=',' close=')'>" +
            "#{status}" +
            "</foreach>" +
            "ORDER BY o.created_at DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    List<Order> selectByUserIdAndStatusInWithPagination(@Param("userId") Long userId, @Param("statuses") List<String> statuses, @Param("offset") int offset, @Param("limit") int limit);

    /**
     * 插入新订单
     */
    @Insert("INSERT INTO orders (user_id, trading_pair_id, order_type, side, price, amount, filled_amount, status, fee_rate, fee, created_at, updated_at) " +
            "VALUES (#{user.id}, #{tradingPair.id}, #{orderType}, #{side}, #{price}, #{amount}, #{filledAmount}, #{status}, #{feeRate}, #{fee}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Order order);

    /**
     * 更新订单
     */
    @Update("UPDATE orders SET filled_amount = #{filledAmount}, status = #{status}, fee = #{fee}, updated_at = #{updatedAt} WHERE id = #{id}")
    int updateById(Order order);

    /**
     * 通过用户 ID 和交易对查找订单
     */
    @Select("SELECT o.*, tp.symbol as trading_pair_symbol FROM orders o LEFT JOIN trading_pairs tp ON o.trading_pair_id = tp.id WHERE o.user_id = #{userId} AND o.trading_pair_id = #{tradingPairId} ORDER BY o.created_at DESC")
    List<Order> findByUserIdAndTradingPairId(@Param("userId") Long userId, @Param("tradingPairId") Long tradingPairId);

    /**
     * 通过状态查找订单
     */
    @Select("SELECT o.*, tp.symbol as trading_pair_symbol FROM orders o LEFT JOIN trading_pairs tp ON o.trading_pair_id = tp.id WHERE o.status = #{status} ORDER BY o.created_at DESC")
    List<Order> findByStatus(@Param("status") String status);

    /**
     * 查找待成交或部分成交的订单（用于撮合）
     */
    @Select("SELECT o.* FROM orders o " +
            "JOIN trading_pair tp ON o.trading_pair_id = tp.id " +
            "WHERE tp.id = #{tradingPairId} " +
            "AND o.status IN ('PENDING', 'PARTIAL') " +
            "AND o.side = #{side} " +
            "ORDER BY o.created_at ASC")
    List<Order> findMatchingOrders(@Param("tradingPairId") Long tradingPairId, @Param("side") String side);

    /**
     * 查找用户的活跃订单
     */
    @Select("<script>" +
            "SELECT o.*, tp.symbol as trading_pair_symbol FROM orders o LEFT JOIN trading_pairs tp ON o.trading_pair_id = tp.id WHERE o.user_id = #{userId} AND o.status IN " +
            "<foreach item='status' collection='statuses' open='(' separator=',' close=')'>" +
            "#{status}" +
            "</foreach>" +
            "</script>")
    List<Order> selectByUserIdAndStatusIn(@Param("userId") Long userId, @Param("statuses") List<String> statuses);

    /**
     * 查找交易对的活跃订单
     */
    @Select("<script>" +
            "SELECT o.*, tp.symbol as trading_pair_symbol FROM orders o LEFT JOIN trading_pairs tp ON o.trading_pair_id = tp.id WHERE o.trading_pair_id = #{tradingPairId} AND o.status IN " +
            "<foreach item='status' collection='statuses' open='(' separator=',' close=')'>" +
            "#{status}" +
            "</foreach>" +
            "</script>")
    List<Order> findByTradingPairIdAndStatusIn(@Param("tradingPairId") Long tradingPairId, @Param("statuses") List<String> statuses);

}
