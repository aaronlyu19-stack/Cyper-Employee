package cn.caijiajia.channelcoreapi.repository.mapper;

import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;

/**
 * <pre>
 * 文件批处理表mapper
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/2
 */
@Mapper
public interface ApiTradeBatchFileMapper extends BaseMapper<TradeBatchFile> {

    /**
     * 按指定条件查询当日最近一次输入类型成功批处理文件
     * 排序条件: updated_at
     * 处理成功: process_status = "S"
     * 输入类型: file_transfer = "I"
     *
     * @param channel            渠道
     * @param tradeBatchFileType 文件类型
     * @return TradeBatchFile
     */
    @Results({
            @Result(column = "id", property = "id"),
            @Result(column = "channel", property = "channel"),
            @Result(column = "file_type", property = "fileType"),
            @Result(column = "file_uuid", property = "fileUuid"),
            @Result(column = "batch_no", property = "batchNo"),
            @Result(column = "superior_no", property = "superiorNo"),
            @Result(column = "file_transfer", property = "fileTransfer"),
            @Result(column = "process_status", property = "processStatus"),
            @Result(column = "code", property = "code"),
            @Result(column = "message", property = "message"),
            @Result(column = "file_name", property = "fileName"),
            @Result(column = "address", property = "address"),
            @Result(column = "created_at", property = "createdAt"),
            @Result(column = "updated_at", property = "updatedAt"),
            @Result(column = "sharding_total", property = "shardingTotal")
    })
    @Select("SELECT id, channel, file_type, file_uuid, batch_no, superior_no, file_transfer, " +
            "process_status, code, message, file_name, address, created_at, updated_at, sharding_total " +
            "FROM bus_trade_batch_file " +
            "WHERE channel = #{channel} " +
            "AND file_type = #{tradeBatchFileType} " +
            "AND process_status = 'S' " +
            "AND file_transfer = 'I' " +
            "AND DATE(created_at) = CURDATE() " +
            "ORDER BY updated_at DESC " +
            "LIMIT 1")
    TradeBatchFile queryTodayLastSuccessInBatchFile(@Param("channel") String channel,
                                                    @Param("tradeBatchFileType") TradeBatchFileType tradeBatchFileType);
}
