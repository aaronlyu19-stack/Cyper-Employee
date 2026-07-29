package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayTrailLog;

public interface RepayTrailLogMapper {
    int insert(RepayTrailLog record);

    int insertSelective(RepayTrailLog record);

    RepayTrailLog selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(RepayTrailLog record);

    int updateByPrimaryKey(RepayTrailLog record);
}