package com.exchange.mapper;

import com.exchange.domain.UserAccount;
import org.apache.ibatis.annotations.*;

/**
 * 用户账户 Mapper
 */
@Mapper
public interface UserAccountMapper {

    /**
     * 通过 ID 查找用户账户
     */
    @Select("SELECT * FROM user_accounts WHERE id = #{id}")
    UserAccount selectById(@Param("id") Long id);

    /**
     * 插入用户账户
     */
    @Insert("INSERT INTO user_accounts (user_id, trading_fee_level, maker_fee, taker_fee, kyc_status, " +
            "google_secret, email_verified, phone_verified, created_at, updated_at) " +
            "VALUES (#{userId}, #{tradingFeeLevel}, #{makerFee}, #{takerFee}, #{kycStatus}, " +
            "#{googleSecret}, #{emailVerified}, #{phoneVerified}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserAccount entity);

    /**
     * 通过 ID 更新用户账户
     */
    @Update("UPDATE user_accounts SET user_id = #{userId}, trading_fee_level = #{tradingFeeLevel}, " +
            "maker_fee = #{makerFee}, taker_fee = #{takerFee}, kyc_status = #{kycStatus}, " +
            "google_secret = #{googleSecret}, email_verified = #{emailVerified}, " +
            "phone_verified = #{phoneVerified}, updated_at = #{updatedAt} WHERE id = #{id}")
    int updateById(UserAccount entity);

    /**
     * 通过 ID 删除用户账户
     */
    @Delete("DELETE FROM user_accounts WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
