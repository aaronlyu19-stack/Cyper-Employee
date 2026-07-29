package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCardBk;

public interface BindCardBkMapper {
    int insert(BindCardBk record);

    int insertSelective(BindCardBk record);

    BindCardBk selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(BindCardBk record);

    int updateByPrimaryKey(BindCardBk record);
}