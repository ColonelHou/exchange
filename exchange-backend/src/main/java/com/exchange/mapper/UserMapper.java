package com.exchange.mapper;

import com.exchange.domain.User;
import org.apache.ibatis.annotations.*;

/**
 * 用户 Mapper
 */
@Mapper
public interface UserMapper {

    /**
     * 通过邮箱查找用户
     */
    @Select("SELECT * FROM users WHERE email = #{email}")
    User selectByEmail(@Param("email") String email);

    /**
     * 通过 ID 查找用户
     */
    @Select("SELECT * FROM users WHERE id = #{id}")
    User selectById(@Param("id") Long id);

    /**
     * 通过手机号查找用户
     */
    @Select("SELECT * FROM users WHERE phone = #{phone}")
    User selectByPhone(@Param("phone") String phone);

    /**
     * 插入用户
     */
    @Insert("INSERT INTO users (email, phone, password_hash, nickname, avatar_url, status, created_at, updated_at) " +
            "VALUES (#{email}, #{phone}, #{passwordHash}, #{nickname}, #{avatarUrl}, #{status}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    /**
     * 通过 ID 更新用户
     */
    @Update("UPDATE users SET email = #{email}, phone = #{phone}, password_hash = #{passwordHash}, " +
            "nickname = #{nickname}, avatar_url = #{avatarUrl}, status = #{status}, updated_at = #{updatedAt} WHERE id = #{id}")
    int updateById(User user);

    /**
     * 检查邮箱是否存在
     */
    @Select("SELECT COUNT(*) > 0 FROM users WHERE email = #{email}")
    boolean existsByEmail(@Param("email") String email);

    /**
     * 检查手机号是否存在
     */
    @Select("SELECT COUNT(*) > 0 FROM users WHERE phone = #{phone}")
    boolean existsByPhone(@Param("phone") String phone);
}
