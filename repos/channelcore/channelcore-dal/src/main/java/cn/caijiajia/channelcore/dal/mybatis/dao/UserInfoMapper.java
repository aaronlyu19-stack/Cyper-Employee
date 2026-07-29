package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;

public interface UserInfoMapper{
    int insert(UserInfo record);

    int insertSelective(UserInfo record);

    UserInfo selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(UserInfo record);

    int updateByPrimaryKey(UserInfo record);
}