package cn.caijiajia.channelcoreapi.repository.mapper;

import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 放款记录Mapper
 *
 * @author liuchenglong
 * @date 2025-02-20 15:13
 */
@Mapper
public interface LendRecordMapper extends BaseMapper<LendRecord> {

    /**
     * 按分片查询待处理数据
     *
     * @param shardingTotal 总分片数
     * @param shardingItem  当前分片
     * @param limit         条数
     * @param lendStatus    借款状态
     * @param channel       渠道
     * @param startTime     查询开始时间
     * @param endTime       查询结束时间
     * @return 待处理数据
     */
    @Select("SELECT * FROM lend_record WHERE " +
            "id % #{shardingTotal} = #{shardingItem} " +
            "and channel = #{channel, jdbcType=VARCHAR} " +
            "and loan_status = #{lendStatus, jdbcType=VARCHAR} " +
            "and updated_at >= #{startTime} " +
            "and updated_at < #{endTime} " +
            "limit #{limit}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "channel", column = "channel"),
            @Result(property = "lendSerial", column = "lend_serial"),
            @Result(property = "orderNo", column = "order_no"),
    })
    List<LendRecord> findLendRecordList(@Param("shardingTotal") int shardingTotal,
                                        @Param("shardingItem") int shardingItem,
                                        @Param("channel") String channel,
                                        @Param("lendStatus") String lendStatus,
                                        @Param("startTime") LocalDateTime startTime,
                                        @Param("endTime") LocalDateTime endTime,
                                        @Param("limit") int limit);
}
