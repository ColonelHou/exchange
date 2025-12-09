package com.exchange.mapper;

import com.exchange.domain.DepositRecord;
import org.apache.ibatis.annotations.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 充值记录 Mapper
 */
@Mapper
public interface DepositRecordMapper {

    /**
     * 通过 ID 查找充值记录
     */
    @Select("SELECT * FROM deposits WHERE id = #{id}")
    DepositRecord selectById(@Param("id") Long id);

    /**
     * 插入充值记录
     */
    @Insert("INSERT INTO deposits (user_id, currency, amount, tx_hash, status, " +
            "confirmations, created_at, confirmed_at) " +
            "VALUES (#{userId}, #{entity.currency}, #{entity.amount}, #{entity.txHash}, #{entity.status}, " +
            "#{entity.confirmations}, #{entity.createdAt}, #{entity.confirmedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "entity.id")
    int insertWithUserId(@Param("userId") Long userId, @Param("entity") DepositRecord entity);

    /**
     * 通过 ID 更新充值记录
     */
    @Update("UPDATE deposits SET currency = #{currency}, amount = #{amount}, " +
            "tx_hash = #{txHash}, status = #{status}, confirmations = #{confirmations}, " +
            "confirmed_at = #{confirmedAt} WHERE id = #{id}")
    int updateById(DepositRecord entity);

    /**
     * 通过 ID 删除充值记录
     */
    @Delete("DELETE FROM deposits WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /**
     * 通过用户 ID 查找充值记录（分页）
     */
    @Select("SELECT * FROM deposits WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<DepositRecord> selectByUserIdList(@Param("userId") Long userId);

    /**
     * 通过用户 ID 分页查找充值记录
     */
    default Page<DepositRecord> selectByUserId(@Param("userId") Long userId, Pageable pageable) {
        List<DepositRecord> records = selectByUserIdList(userId);
        int pageNumber = pageable.getPageNumber();
        int pageSize = pageable.getPageSize();
        int start = pageNumber * pageSize;
        int end = Math.min(start + pageSize, records.size());

        List<DepositRecord> pageContent = records.subList(start, Math.max(start, end));
        return new PageImpl<>(pageContent, pageable, records.size());
    }
}
