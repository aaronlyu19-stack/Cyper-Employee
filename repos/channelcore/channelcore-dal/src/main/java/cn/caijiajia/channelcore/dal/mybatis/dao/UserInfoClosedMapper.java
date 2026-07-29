package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfoClosed;

public interface UserInfoClosedMapper {
    int insert(UserInfoClosed record);

    int insertSelective(UserInfoClosed record);

    UserInfoClosed selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(UserInfoClosed record);

    int updateByPrimaryKey(UserInfoClosed record);
}