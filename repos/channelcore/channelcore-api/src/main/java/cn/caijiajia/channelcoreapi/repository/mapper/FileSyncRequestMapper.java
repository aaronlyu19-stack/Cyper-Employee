package cn.caijiajia.channelcoreapi.repository.mapper;

import cn.caijiajia.channelcoreapi.api.job.JobCommonBo;
import cn.caijiajia.channelcoreapi.repository.po.FileSyncRequest;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * Title: FileSyncRequest
 * Description: FileSyncRequest
 * Copyright: 数禾科技 Copyright(c) 2025-01-10
 *
 * @author firekylin
 */
public interface FileSyncRequestMapper extends BaseMapper<FileSyncRequest> {
    @Select("SELECT * FROM file_sync_request " +
            "WHERE status = #{jobCommonBo.handleStatus} " +
            "and id % #{jobCommonBo.shardingTotal} = #{jobCommonBo.shardingItem} " +
            "and retry_count <=  #{jobCommonBo.retryLimit} " +
            "limit #{jobCommonBo.limtCnt}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "serial", column = "serial"),
            @Result(property = "bizSerial", column = "biz_serial"),
            @Result(property = "channel", column = "channel"),
            @Result(property = "entryScene", column = "entry_scene"),
            @Result(property = "status", column = "status"),
            @Result(property = "fileInfo", column = "file_info"),
            @Result(property = "retryCount", column = "retry_count"),
    })
    List<FileSyncRequest> queryHandleData(@Param("jobCommonBo") JobCommonBo jobCommonBo);

    @Update("update file_sync_request set status = #{status}, retry_count = retry_count + 1 " +
            " WHERE serial = #{serial}" +
            " and status = #{sourceStatus} " +
            " and channel = #{channel}")
    void updateStatusAndRetryCount(@Param("serial")  String serial, @Param("channel") String channel, @Param("sourceStatus") String sourceStatus, @Param("status") String status);
}
