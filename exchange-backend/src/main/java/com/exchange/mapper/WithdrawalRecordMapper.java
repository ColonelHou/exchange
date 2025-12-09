package com.exchange.mapper;

import com.exchange.domain.WithdrawalRecord;
import org.apache.ibatis.annotations.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 提现记录 Mapper
 */
@Mapper
public interface WithdrawalRecordMapper {

    /**
     * 通过 ID 查找提现记录
     */
    @Select("SELECT * FROM withdrawals WHERE id = #{id}")
    WithdrawalRecord selectById(@Param("id") Long id);

    /**
     * 插入提现记录
     */
    @Insert("INSERT INTO withdrawals (user_id, currency, amount, address, tx_hash, status, " +
            "fee, created_at, processed_at) " +
            "VALUES (#{userId}, #{entity.currency}, #{entity.amount}, #{entity.address}, #{entity.txHash}, #{entity.status}, " +
            "#{entity.fee}, #{entity.createdAt}, #{entity.processedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "entity.id")
    int insertWithUserId(@Param("userId") Long userId, @Param("entity") WithdrawalRecord entity);

    /**
     * 通过 ID 更新提现记录
     */
    @Update("UPDATE withdrawals SET currency = #{currency}, amount = #{amount}, " +
            "address = #{address}, tx_hash = #{txHash}, status = #{status}, fee = #{fee}, " +
            "processed_at = #{processedAt} WHERE id = #{id}")
    int updateById(WithdrawalRecord entity);

    /**
     * 通过 ID 删除提现记录
     */
    @Delete("DELETE FROM withdrawals WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /**
     * 通过用户 ID 查找提现记录列表
     */
    @Select("SELECT * FROM withdrawals WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<WithdrawalRecord> selectByUserIdList(@Param("userId") Long userId);

    /**
     * 通过用户 ID 分页查找提现记录
     */
    default Page<WithdrawalRecord> selectByUserId(@Param("userId") Long userId, Pageable pageable) {
        List<WithdrawalRecord> records = selectByUserIdList(userId);
        int pageNumber = pageable.getPageNumber();
        int pageSize = pageable.getPageSize();
        int start = pageNumber * pageSize;
        int end = Math.min(start + pageSize, records.size());

        List<WithdrawalRecord> pageContent = records.subList(start, Math.max(start, end));
        return new PageImpl<>(pageContent, pageable, records.size());
    }
}
