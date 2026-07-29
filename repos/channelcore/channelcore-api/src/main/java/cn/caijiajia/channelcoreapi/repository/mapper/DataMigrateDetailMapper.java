package cn.caijiajia.channelcoreapi.repository.mapper;

import cn.caijiajia.channelcoreapi.repository.po.DataMigrateDetail;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * Title: DataMigrateDetail
 * Description: DataMigrateDetail
 * Copyright: 数禾科技 Copyright(c) 2024-11-21
 *
 * @author firekylin
 */
public interface DataMigrateDetailMapper extends BaseMapper<DataMigrateDetail> {


    @Select("<script>" +
            "SELECT * FROM data_migrate_detail " +
            "WHERE handle_status = #{status} " +
            "AND task_id IN " +
            "<foreach collection='taskIds' item='taskId' open='(' separator=',' close=')'>" +
            "#{taskId}" +
            "</foreach> " +
            "AND id % #{shardingTotal} = #{shardingItem} " +
            "ORDER BY id " +
            "LIMIT #{limit}" +
            "</script>")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "taskId", column = "task_id"),
            @Result(property = "batchNo", column = "batch_no"),
            @Result(property = "uid", column = "uid"),
            @Result(property = "bizKey", column = "biz_key"),
            @Result(property = "dynamicFields", column = "dynamic_fields"),
            @Result(property = "handleStatus", column = "handle_status")
    })
    List<DataMigrateDetail> queryDataMigrateDetail(
            @Param("taskIds") List<Long> taskIds,
            @Param("status") String status,
            @Param("limit") Integer limit,
            @Param("shardingTotal") Integer shardingTotal,
            @Param("shardingItem") Integer shardingItem
    );

}
