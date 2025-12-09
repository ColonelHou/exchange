package com.exchange.mapper;

import com.exchange.domain.LeveragePosition;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * 杠杆头寸 Mapper
 */
@Mapper
public interface LeveragePositionMapper {

    /**
     * 获取用户的所有开仓头寸
     */
    @Select("SELECT * FROM leverage_positions WHERE user_id = #{userId} AND status = 'OPEN' ORDER BY opened_at DESC")
    List<LeveragePosition> findOpenPositions(@Param("userId") Long userId);

    /**
     * 获取用户的所有头寸（分页）
     */
    @Select("SELECT * FROM leverage_positions WHERE user_id = #{userId} ORDER BY opened_at DESC")
    List<LeveragePosition> findByUserId(@Param("userId") Long userId);

    /**
     * 获取用户特定状态的头寸
     */
    @Select("SELECT * FROM leverage_positions WHERE user_id = #{userId} AND status = #{status} ORDER BY opened_at DESC")
    List<LeveragePosition> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") String status);

    /**
     * 获取应该清算的头寸（保证金率低于清算线）
     */
    @Select("SELECT * FROM leverage_positions WHERE status = 'OPEN' AND margin_rate < maintenance_margin_rate")
    List<LeveragePosition> findLiquidatablePositions();

    /**
     * 获取用户特定交易对的开仓头寸
     */
    @Select("SELECT * FROM leverage_positions WHERE user_id = #{userId} AND trading_pair_id = #{tradingPairId} AND status = 'OPEN'")
    Optional<LeveragePosition> findOpenPositionByUserAndPair(@Param("userId") Long userId, @Param("tradingPairId") Long tradingPairId);

    /**
     * 统计用户的开仓头寸数量
     */
    @Select("SELECT COUNT(*) FROM leverage_positions WHERE user_id = #{userId} AND status = 'OPEN'")
    long countOpenPositions(@Param("userId") Long userId);

    /**
     * 获取用户的总借贷额
     */
    @Select("SELECT COALESCE(SUM(loan_amount), 0) FROM leverage_positions WHERE user_id = #{userId} AND status = 'OPEN'")
    BigDecimal getTotalLoanAmount(@Param("userId") Long userId);

    /**
     * 获取所有头寸
     */
    @Select("SELECT * FROM leverage_positions")
    List<LeveragePosition> selectAll();

    /**
     * 通过ID获取头寸
     */
    @Select("SELECT * FROM leverage_positions WHERE id = #{id}")
    LeveragePosition selectById(@Param("id") Long id);

    /**
     * 通过用户ID获取头寸
     */
    @Select("SELECT * FROM leverage_positions WHERE user_id = #{userId} ORDER BY opened_at DESC")
    List<LeveragePosition> selectByUserId(@Param("userId") Long userId);

    /**
     * 插入头寸
     */
    @Insert("INSERT INTO leverage_positions " +
            "(user_id, trading_pair_id, leverage, side, open_price, current_price, amount, loan_amount, " +
            "interest, status, initial_margin, maintenance_margin_rate, liquidation_price, pnl, pnl_rate, " +
            "margin_rate, opened_at, closed_at, liquidated_at, created_at, updated_at) " +
            "VALUES (#{userId}, #{tradingPairId}, #{leverage}, #{side}, #{openPrice}, #{currentPrice}, " +
            "#{amount}, #{loanAmount}, #{interest}, #{status}, #{initialMargin}, #{maintenanceMarginRate}, " +
            "#{liquidationPrice}, #{pnl}, #{pnlRate}, #{marginRate}, #{openedAt}, #{closedAt}, " +
            "#{liquidatedAt}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(LeveragePosition position);

    /**
     * 通过ID更新头寸
     */
    @Update("UPDATE leverage_positions SET " +
            "current_price = #{currentPrice}, status = #{status}, pnl = #{pnl}, pnl_rate = #{pnlRate}, " +
            "margin_rate = #{marginRate}, interest = #{interest}, closed_at = #{closedAt}, " +
            "liquidated_at = #{liquidatedAt}, updated_at = #{updatedAt} " +
            "WHERE id = #{id}")
    int updateById(LeveragePosition position);

    /**
     * 通过用户ID分页获取头寸
     */
    @Select("SELECT * FROM leverage_positions WHERE user_id = #{userId} ORDER BY opened_at DESC LIMIT #{limit} OFFSET #{offset}")
    List<LeveragePosition> selectByUserIdWithPagination(@Param("userId") Long userId,
                                                      @Param("limit") int limit,
                                                      @Param("offset") int offset);

    /**
     * 统计用户头寸总数
     */
    @Select("SELECT COUNT(*) FROM leverage_positions WHERE user_id = #{userId}")
    long countByUserId(@Param("userId") Long userId);
}
