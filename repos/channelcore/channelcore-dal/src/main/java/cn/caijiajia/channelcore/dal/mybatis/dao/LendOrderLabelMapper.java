package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderLabel;

public interface LendOrderLabelMapper {
    int insert(LendOrderLabel record);

    int insertSelective(LendOrderLabel record);

    LendOrderLabel selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(LendOrderLabel record);

    int updateByPrimaryKey(LendOrderLabel record);
}