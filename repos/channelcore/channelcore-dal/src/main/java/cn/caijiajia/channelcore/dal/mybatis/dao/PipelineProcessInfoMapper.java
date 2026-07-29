package cn.caijiajia.channelcore.dal.mybatis.dao;

import org.apache.ibatis.annotations.Mapper;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessInfoPersistence;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;

@Mapper
public interface PipelineProcessInfoMapper extends BaseMapper<PipelineProcessInfoPersistence>{
    int insert(PipelineProcessInfoPersistence record);

    int insertSelective(PipelineProcessInfoPersistence record);

    PipelineProcessInfoPersistence selectByPrimaryKey(Long id);
}