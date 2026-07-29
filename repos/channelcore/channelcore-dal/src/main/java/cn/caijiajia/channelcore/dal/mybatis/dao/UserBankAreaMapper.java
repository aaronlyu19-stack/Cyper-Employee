package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.UserBankArea;

public interface UserBankAreaMapper {
    int insert(UserBankArea record);

    int insertSelective(UserBankArea record);

    UserBankArea selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(UserBankArea record);

    int updateByPrimaryKey(UserBankArea record);
}