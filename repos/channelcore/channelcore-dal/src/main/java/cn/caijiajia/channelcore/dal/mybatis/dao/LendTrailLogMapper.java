package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;

public interface LendTrailLogMapper {
    int insert(LendTrailLog record);

    int insertSelective(LendTrailLog record);

    LendTrailLog selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(LendTrailLog record);

    int updateByPrimaryKey(LendTrailLog record);
}