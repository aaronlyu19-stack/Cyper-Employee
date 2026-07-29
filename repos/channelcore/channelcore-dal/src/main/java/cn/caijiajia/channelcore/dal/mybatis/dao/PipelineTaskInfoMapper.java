package cn.caijiajia.channelcore.dal.mybatis.dao;

import org.apache.ibatis.annotations.Mapper;

import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineTaskInfoPersistence;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;

@Mapper
public interface PipelineTaskInfoMapper extends BaseMapper<PipelineTaskInfoPersistence>{
    int insert(PipelineTaskInfoPersistence record);

    int insertSelective(PipelineTaskInfoPersistence record);

    PipelineTaskInfoPersistence selectByPrimaryKey(Long id);
}