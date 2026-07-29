package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.CardOperationLog;

public interface CardOperationLogMapper {
    int insert(CardOperationLog record);

    int insertSelective(CardOperationLog record);

    CardOperationLog selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(CardOperationLog record);

    int updateByPrimaryKey(CardOperationLog record);
}