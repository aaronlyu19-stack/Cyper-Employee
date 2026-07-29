package cn.caijiajia.channelcoreapi.repository.mapper;

import java.util.List;

import org.apache.ibatis.annotations.*;

import cn.caijiajia.channelcoreapi.repository.po.ContractDetailFile;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;

/**
 * 协议对账文件
 * @author shaowei.duan
 * @date 2025-06-11
 */
@Mapper
public interface ContractDetailFileMapper extends BaseMapper<ContractDetailFile> {
    
    /**
     * 基于uk主键进行更新操作
     * 
     * 注意: 数据长度小于两千
     * @param detail 数据长度小于两千
     * @return 更新数量
     */
    @Insert("<script> "
            + "INSERT INTO contract_detail_file (batch_no,scene_type,biz_serial,template_code,contract_path,bucket_name,uid,line_no,channel,code,extend_info) "
            + " VALUES "
            + "<foreach collection='list' item='item' separator=','>"
              + "(#{item.batchNo}, #{item.sceneType}, #{item.bizSerial}, #{item.templateCode}, #{item.contractPath}, #{item.bucketName}, #{item.uid}, #{item.lineNo}, #{item.channel}, #{item.code}, #{item.extendInfo})"
            + "</foreach>"
            + " ON DUPLICATE KEY UPDATE "
            + " scene_type = VALUES(scene_type),contract_path = VALUES(contract_path)"
          + "</script>")
    int batchInsertonDupkeyUpd (@Param("list") List<ContractDetailFile> detail);

    /**
     * 查询虚拟协议模版占位的分片数据
     *
     * @param batchNoList 批次号
     * @param channel 渠道
     * @param sceneType 协议场景
     * @param codeList code码状态
     * @param shardingTotal 分片总数
     * @param shardingItem 分片序号
     * @param limit 查询条数
     * @return 协议明细
     */
    @Select("<script> select * from contract_detail_file where " +
            "id % #{shardingTotal} = #{shardingItem} " +
            "and channel = #{channel} and batch_no in " +
            "<foreach collection='batchNoList' item='batchNo' open='(' separator=',' close=')'>" +
            "#{batchNo}" +
            "</foreach> " +
            "and template_code = 'virtual_template' " +
            "and scene_type = #{sceneType} and code in " +
            "<foreach collection='codeList' item='code' open='(' separator=',' close=')'>" +
            "#{code}" +
            "</foreach> " +
            "order by id asc limit #{limit} </script>")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "batchNo", column = "batch_no"),
            @Result(property = "bizSerial", column = "biz_serial"),
            @Result(property = "sceneType", column = "scene_type"),
            @Result(property = "templateCode", column = "template_code"),
            @Result(property = "contractPath", column = "contract_path"),
            @Result(property = "bucketName", column = "bucket_name"),
            @Result(property = "uid", column = "uid"),
            @Result(property = "lineNo", column = "line_no"),
            @Result(property = "channel", column = "channel"),
            @Result(property = "code", column = "code"),
            @Result(property = "message", column = "message"),
            @Result(property = "extendInfo", column = "extend_info"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "updatedAt", column = "updated_at"),
    })
    List<ContractDetailFile> queryVirtualTemplateWithSharding(@Param("batchNoList") List<String> batchNoList,
                                                           @Param("channel") String channel,
                                                           @Param("sceneType") String sceneType,
                                                           @Param("codeList") List<String> codeList,
                                                           @Param("shardingTotal") Integer shardingTotal,
                                                           @Param("shardingItem") Integer shardingItem,
                                                           @Param("limit") Integer limit);

}
