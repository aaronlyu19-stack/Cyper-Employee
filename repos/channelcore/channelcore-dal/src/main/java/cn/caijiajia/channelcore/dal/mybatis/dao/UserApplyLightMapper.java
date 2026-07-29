package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLight;

public interface UserApplyLightMapper {
    int insert(UserApplyLight record);

    int insertSelective(UserApplyLight record);

    UserApplyLight selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(UserApplyLight record);

    int updateByPrimaryKey(UserApplyLight record);
}