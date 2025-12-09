package com.exchange.mapper;

import com.exchange.domain.LeverageLoan;
import org.apache.ibatis.annotations.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

/**
 * 杠杆借贷 Mapper
 */
@Mapper
public interface LeverageLoanMapper {

    /**
     * 获取用户的活跃借贷记录
     */
    @Select("SELECT l.* FROM leverage_loan l " +
            "JOIN user u ON l.user_id = u.id " +
            "WHERE u.id = #{userId} AND l.status = 'ACTIVE' " +
            "ORDER BY l.borrowed_at DESC")
    List<LeverageLoan> findActiveLoansByUser(@Param("userId") Long userId);

    /**
     * 获取用户的所有借贷记录（分页）
     */
    @Select("SELECT * FROM leverage_loan WHERE user_id = #{userId} ORDER BY borrowed_at DESC")
    List<LeverageLoan> findByUserId(@Param("userId") Long userId);

    /**
     * 获取特定头寸的借贷记录
     */
    @Select("SELECT l.* FROM leverage_loan l " +
            "WHERE l.position_id = #{positionId} " +
            "ORDER BY l.borrowed_at DESC")
    List<LeverageLoan> findByPositionId(@Param("positionId") Long positionId);

    /**
     * 获取用户特定状态的借贷记录
     */
    @Select("SELECT l.* FROM leverage_loan l " +
            "JOIN user u ON l.user_id = u.id " +
            "WHERE u.id = #{userId} AND l.status = #{status} " +
            "ORDER BY l.borrowed_at DESC")
    List<LeverageLoan> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") String status);

    /**
     * 获取用户的总活跃借贷额
     */
    @Select("SELECT COALESCE(SUM(l.amount), 0) FROM leverage_loan l " +
            "JOIN user u ON l.user_id = u.id " +
            "WHERE u.id = #{userId} AND l.status = 'ACTIVE'")
    BigDecimal getTotalActiveLoanAmount(@Param("userId") Long userId);

    /**
     * 获取用户的总未还利息
     */
    @Select("SELECT COALESCE(SUM(l.accumulated_interest - l.repaid_interest), 0) FROM leverage_loan l " +
            "JOIN user u ON l.user_id = u.id " +
            "WHERE u.id = #{userId} AND l.status = 'ACTIVE'")
    BigDecimal getTotalUnpaidInterest(@Param("userId") Long userId);

    /**
     * 获取用户的活跃借贷条数
     */
    @Select("SELECT COUNT(l.id) FROM leverage_loan l " +
            "JOIN user u ON l.user_id = u.id " +
            "WHERE u.id = #{userId} AND l.status = 'ACTIVE'")
    long countActiveLoans(@Param("userId") Long userId);

    /**
     * 通过ID获取借贷记录
     */
    @Select("SELECT * FROM leverage_loan WHERE id = #{id}")
    LeverageLoan selectById(@Param("id") Long id);

    /**
     * 插入借贷记录
     */
    @Insert("INSERT INTO leverage_loan " +
            "(user_id, position_id, currency, amount, interest_rate, accumulated_interest, repaid_interest, repaid_amount, " +
            "status, borrowed_at, repaid_at, created_at, updated_at) " +
            "VALUES (#{loan.user.id}, #{loan.position.id}, #{loan.currency}, #{loan.amount}, #{loan.interestRate}, " +
            "#{loan.accumulatedInterest}, #{loan.repaidInterest}, #{loan.repaidAmount}, #{loan.status}, " +
            "#{loan.borrowedAt}, #{loan.repaidAt}, #{loan.createdAt}, #{loan.updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "loan.id")
    int insert(@Param("loan") LeverageLoan loan);

    /**
     * 通过ID更新借贷记录
     */
    @Update("UPDATE leverage_loan SET " +
            "user_id = #{entity.user.id}, position_id = #{entity.position.id}, currency = #{entity.currency}, " +
            "amount = #{entity.amount}, interest_rate = #{entity.interestRate}, accumulated_interest = #{entity.accumulatedInterest}, " +
            "repaid_interest = #{entity.repaidInterest}, repaid_amount = #{entity.repaidAmount}, status = #{entity.status}, " +
            "borrowed_at = #{entity.borrowedAt}, repaid_at = #{entity.repaidAt}, updated_at = #{entity.updatedAt} " +
            "WHERE id = #{entity.id}")
    int updateById(@Param("entity") LeverageLoan entity);

    /**
     * 通过用户ID选择活跃借贷（兼容Service中的调用）
     */
    @Select("SELECT l.* FROM leverage_loan l " +
            "JOIN user u ON l.user_id = u.id " +
            "WHERE u.id = #{userId} AND l.status = 'ACTIVE' " +
            "ORDER BY l.borrowed_at DESC")
    List<LeverageLoan> selectActiveLoansByUser(@Param("userId") Long userId);

    /**
     * 通过头寸ID选择借贷（兼容Service中的调用）
     */
    @Select("SELECT l.* FROM leverage_loan l " +
            "WHERE l.position_id = #{positionId} " +
            "ORDER BY l.borrowed_at DESC")
    List<LeverageLoan> selectByPositionId(@Param("positionId") Long positionId);
}
