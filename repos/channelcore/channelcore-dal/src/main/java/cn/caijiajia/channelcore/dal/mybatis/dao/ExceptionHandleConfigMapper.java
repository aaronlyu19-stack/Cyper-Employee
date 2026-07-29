package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.ExceptionHandleConfig;

public interface ExceptionHandleConfigMapper {
    int insert(ExceptionHandleConfig record);

    int insertSelective(ExceptionHandleConfig record);

    ExceptionHandleConfig selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(ExceptionHandleConfig record);

    int updateByPrimaryKey(ExceptionHandleConfig record);
}