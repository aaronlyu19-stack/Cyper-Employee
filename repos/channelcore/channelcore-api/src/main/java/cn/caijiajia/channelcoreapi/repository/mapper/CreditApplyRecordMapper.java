package cn.caijiajia.channelcoreapi.repository.mapper;

import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <pre>
 * 进件记录mapper
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/2
 */
@Mapper
public interface CreditApplyRecordMapper extends BaseMapper<CreditApplyRecord> {

    @Select("SELECT * FROM credit_apply_record WHERE id % #{shardingTotal} = #{shardingItem} and credit_status = 'PRE_PROCESSING' order by updated_at desc limit #{limit}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "lawId", column = "law_id"),
            @Result(property = "channel", column = "channel"),
            @Result(property = "creditStatus", column = "credit_status"),
            @Result(property = "updatedAt", column = "updated_at"),
            @Result(property = "requestSerial", column = "request_serial"),
    })
    List<CreditApplyRecord> findPreProcessingRecord(@Param("shardingTotal") int shardingTotal, @Param("shardingItem") int shardingItem, @Param("limit") int limit);

    /**
     * 根据渠道和时间范围查询授信流水号
     *
     * 注意事项:
     * 1. 限制最多返回2000条记录，防止大数据量导致OOM
     * 2. 按创建时间倒序排列，优先返回最新的授信记录
     * 3. 如果结果超过2000条，建议缩小时间范围分批查询
     * 4. 需要确保数据库有(channel, created_at)联合索引以提高查询性能
     *
     * @param channel   渠道标识
     * @param startTime 开始时间（包含）
     * @param endTime   结束时间（包含）
     * @return 授信流水号列表（最多2000条，按创建时间倒序）
     */
    @Select("SELECT request_serial FROM credit_apply_record " +
            "WHERE channel = #{channel} " +
            "AND created_at >= #{startTime} " +
            "AND created_at <= #{endTime} " +
            "ORDER BY created_at DESC " +
            "LIMIT 2000")
    List<String> findRequestSerialsByChannelAndTimeRange(@Param("channel") String channel,
                                                          @Param("startTime") LocalDateTime startTime,
                                                          @Param("endTime") LocalDateTime endTime);
}
