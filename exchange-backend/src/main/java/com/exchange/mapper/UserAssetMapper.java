package com.exchange.mapper;

import com.exchange.domain.UserAsset;
import org.apache.ibatis.annotations.*;

/**
 * 用户资产汇总 Mapper
 */
@Mapper
public interface UserAssetMapper {

    /**
     * 通过 ID 查找用户资产
     */
    @Select("SELECT * FROM assets WHERE id = #{id}")
    UserAsset selectById(@Param("id") Long id);

    /**
     * 插入用户资产
     */
    @Insert("INSERT INTO assets (user_id, total_btc, total_usdt, total_cny, created_at, updated_at) " +
            "VALUES (#{userId}, #{totalBtc}, #{totalUsdt}, #{totalCny}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserAsset entity);

    /**
     * 通过 ID 更新用户资产
     */
    @Update("UPDATE assets SET user_id = #{userId}, total_btc = #{totalBtc}, " +
            "total_usdt = #{totalUsdt}, total_cny = #{totalCny}, updated_at = #{updatedAt} WHERE id = #{id}")
    int updateById(UserAsset entity);

    /**
     * 通过 ID 删除用户资产
     */
    @Delete("DELETE FROM assets WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
